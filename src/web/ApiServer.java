package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import exception.AIServiceException;
import exception.AuthException;
import exception.DailyLimitExceededException;
import exception.InsufficientCoinsException;
import exception.InvalidInputException;
import exception.InventoryFullException;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.concurrent.Executors;
import model.Admin;
import model.Companion;
import model.Inventory;
import model.ShopItem;
import model.StoryChapter;
import model.Student;
import model.StudyLog;
import model.StudyResult;
import model.User;
import service.GameEngine;
import service.ReportGenerator;
import service.ShopManager;
import service.StoryManager;
import service.UserManager;

/**
 * The web server. It does two jobs:
 *   1. Static files: sends the pages in web/ (html, css, js, images) to the browser.
 *   2. API: every /api/... request calls one of the managers and replies with JSON.
 *
 * ApiServer contains NO game rules. It only converts request parameters into
 * Java values, calls the backend, and turns the result (or the exception) into JSON.
 * The full API contract is in docs/scope-cheng.md section 4.
 * Owner: Cheng
 */
public class ApiServer {

    /** Folder that holds the front-end pages. */
    private static final String WEB_FOLDER = "web";

    private UserManager userManager;
    private ShopManager shopManager;
    private GameEngine gameEngine;
    private StoryManager storyManager;
    private ReportGenerator reportGenerator;

    /** Every browser's login (sid cookie -> User), so many people can use StudyPal at once. */
    private Sessions sessions = new Sessions();

    /**
     * Who sent the request being handled right now (null = not logged in), and its sid.
     * handleApi sets these from the request's cookie before routing. Requests run one at a
     * time (handleApi is synchronized), so plain fields are safe here.
     */
    private User currentUser;
    private String currentSid;
    /** A Set-Cookie header to add to the reply being built (login / logout), or null. */
    private String replyCookie;
    /** "; Secure" when the site is served over HTTPS (COOKIE_SECURE=true in config.txt), else "". */
    private String cookieSecure = "";

    /** Wrong recovery-code tries (5 wrong lock an account's reset for 15 minutes). */
    private PasswordResets resets = new PasswordResets();

    /** Online behind HTTPS: the browser then only sends the login cookie over encrypted connections. */
    public void setSecureCookies(boolean secure) {
        cookieSecure = secure ? "; Secure" : "";
    }

    public ApiServer(UserManager um, ShopManager sm, GameEngine ge, StoryManager st, ReportGenerator rg) {
        this.userManager = um;
        this.shopManager = sm;
        this.gameEngine = ge;
        this.storyManager = st;
        this.reportGenerator = rg;
        this.currentUser = null;
        this.currentSid = null;
    }

    /**
     * Starts the server on the given port (StudyPal uses 8080).
     * If the port is already taken (usually StudyPal is already running in another
     * window), we print a clear message and stop the program.
     */
    public void start(int port) {
        try {
            // HttpServer is a small web server that comes with the JDK (no library needed).
            // "127.0.0.1" = only this computer can connect, so nobody else on the
            // network can use the logged-in account (and Windows Firewall does not ask).
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);

            // createContext links a URL prefix to the code that handles it.
            // "exchange -> handleApi(exchange)" is a lambda: a short way to pass a method
            // as a value. It means "for each request (exchange), call handleApi(exchange)".
            // The longest matching prefix wins, so /api/... goes to handleApi, everything else to handleStatic.
            server.createContext("/api/", exchange -> handleApi(exchange));
            server.createContext("/", exchange -> handleStatic(exchange));

            // Thread pool: up to 8 requests are handled at the same time.
            // Without it, while one request waits 10-20 seconds for the AI,
            // the browser could not even load CSS or images.
            server.setExecutor(Executors.newFixedThreadPool(8));
            server.start();
        } catch (BindException e) {
            System.out.println("Port " + port + " is already in use.");
            System.out.println("StudyPal may already be running in another window. Close it and try again.");
            System.exit(1);
        } catch (IOException e) {
            System.out.println("Could not start the web server: " + e.getMessage());
            System.exit(1);
        }
    }

    // =====================================================================
    //  API requests
    // =====================================================================

    /**
     * Handles every /api/... request and always replies with JSON (HTTP 200).
     *
     * "synchronized" = only ONE API request runs at a time; the others wait their turn.
     * currentUser and the teammates' arrays were not written for several threads,
     * and two requests changing them (or saving files) at the same moment could
     * corrupt the data. Static files are not synchronized, so pages still load
     * while an API request is waiting for the AI.
     */
    private synchronized void handleApi(HttpExchange exchange) {
        String json;
        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            // GET requests have no parameters; POST parameters are in the body
            String[][] params = new String[0][2];
            if (method.equals("POST")) {
                params = parseParams(readBody(exchange));
            }

            // who is this? (the sid cookie from login)
            currentSid = readCookie(exchange, "sid");
            currentUser = sessions.find(currentSid);
            replyCookie = null;

            json = route(method, path, params);

            // FRAMEWORK.md 6.1: save everything after every successful POST
            if (method.equals("POST") && json.startsWith("{\"ok\":true")) {
                saveEverything();
            }
        } catch (Exception e) {
            if (isGameException(e)) {
                // one of our 6 custom exceptions: show its name and message on the page
                json = JsonUtil.error(e);
            } else {
                // a bug we did not expect (e.g. NullPointerException):
                // print the details for us, send a short message to the page, never crash
                e.printStackTrace();
                json = "{" + JsonUtil.field("ok", false)
                        + "," + JsonUtil.field("error", "ServerError")
                        + "," + JsonUtil.field("message", "Unexpected server error ("
                                + e.getClass().getSimpleName() + "). Details are in the Java console.")
                        + "}";
            }
        }
        sendJson(exchange, json);
    }

    /** Picks the handler for one API path. Returns the JSON reply. */
    private String route(String method, String path, String[][] params) throws Exception {
        boolean get = method.equals("GET");
        boolean post = method.equals("POST");

        // ----- account -----
        if (post && path.equals("/api/register")) {
            return register(params);
        } else if (post && path.equals("/api/login")) {
            return login(params);
        } else if (post && path.equals("/api/logout")) {
            return logout();
        } else if (get && path.equals("/api/me")) {
            return me();
        } else if (post && path.equals("/api/profile")) {
            return saveProfile(params);
        } else if (post && path.equals("/api/password/recover")) {
            return recoverPassword(params);
        } else if (post && path.equals("/api/settings/recovery")) {
            return newRecoveryCode(params);
        } else if (post && path.equals("/api/settings/theme")) {
            return saveTheme(params);
        } else if (post && path.equals("/api/settings/password")) {
            return changePassword(params);
        } else if (post && path.equals("/api/settings/goals")) {
            return saveGoals(params);
        } else if (post && path.equals("/api/settings/rename")) {
            return renameCompanion(params);
        } else if (post && path.equals("/api/companion/create")) {
            return createCompanion(params);
        }

        // ----- student game -----
        else if (get && path.equals("/api/status")) {
            return status();
        } else if (post && path.equals("/api/study/parse")) {
            return parseStudy(params);
        } else if (post && path.equals("/api/study/log")) {
            return logStudy(params);
        } else if (post && path.equals("/api/day/next")) {
            return nextDay();
        } else if (get && path.equals("/api/shop")) {
            return shop();
        } else if (post && path.equals("/api/shop/buy")) {
            return buy(params);
        } else if (get && path.equals("/api/inventory")) {
            return inventory();
        } else if (post && path.equals("/api/inventory/use")) {
            return useItem(params);
        } else if (get && path.equals("/api/story")) {
            return story();
        } else if (get && path.equals("/api/reports")) {
            return reports();
        } else if (post && path.equals("/api/report/weekly")) {
            return weeklyReport(params);
        }

        // ----- admin -----
        else if (get && path.equals("/api/admin/items")) {
            requireAdmin();
            return ok(JsonUtil.fieldJson("items", itemsJson(shopManager.getItems(), false)));
        } else if (post && path.equals("/api/admin/items/add")) {
            return addItem(params);
        } else if (post && path.equals("/api/admin/items/delete")) {
            return deleteItem(params);
        } else if (get && path.equals("/api/admin/students")) {
            return students();
        }

        // no route matched (wrong path, or GET used where POST is needed)
        return "{" + JsonUtil.field("ok", false)
                + "," + JsonUtil.field("error", "NotFound")
                + "," + JsonUtil.field("message", "Unknown API: " + method + " " + path)
                + "}";
    }

    // ----- account routes -----

    /** POST /api/register  username, password */
    private String register(String[][] params) throws AuthException, InvalidInputException {
        Student s = userManager.register(getParam(params, "username"), getParam(params, "password"));
        // shown once on the page: the way to reset a forgotten password
        String recoveryCode = userManager.newRecoveryCode(s);
        return ok(JsonUtil.field("message", "Account created for " + s.getUsername() + ". You can log in now.")
                + "," + JsonUtil.field("recoveryCode", recoveryCode));
    }

    /** POST /api/login  username, password. Starts a session and sends its sid cookie. */
    private String login(String[][] params) throws AuthException {
        currentUser = userManager.login(getParam(params, "username"), getParam(params, "password"));
        startSession(currentUser);
        return ok(userFields(currentUser));
    }

    /** POST /api/logout : ends this browser's session and clears its cookie. */
    private String logout() {
        if (currentSid != null) {
            sessions.remove(currentSid);
        }
        currentUser = null;
        // Max-Age=0 tells the browser to delete the cookie
        replyCookie = "sid=; Path=/; Max-Age=0; HttpOnly; SameSite=Lax" + cookieSecure;
        return ok("");
    }

    /**
     * Logs a user in on this browser: a new random sid, sent back as a cookie.
     * HttpOnly = page scripts cannot read it; SameSite=Lax = other sites cannot send it in
     * their forms; Max-Age = it lasts 7 days.
     */
    private void startSession(User user) {
        if (currentSid != null) {
            sessions.remove(currentSid);   // a fresh sid on every login
        }
        currentSid = sessions.create(user);
        replyCookie = "sid=" + currentSid + "; Path=/; Max-Age=" + (Sessions.MAX_AGE_MS / 1000)
                + "; HttpOnly; SameSite=Lax" + cookieSecure;
    }

    /** The value of one cookie from the request ("" if it is not there). */
    private String readCookie(HttpExchange exchange, String name) {
        String header = exchange.getRequestHeaders().getFirst("Cookie");
        if (header == null) {
            return "";
        }
        String[] parts = header.split(";");
        for (int i = 0; i < parts.length; i++) {
            String[] kv = parts[i].trim().split("=", 2);
            if (kv.length == 2 && kv[0].equals(name)) {
                return kv[1];
            }
        }
        return "";
    }

    /** GET /api/me : who is logged in (every page calls this when it loads) */
    private String me() {
        if (currentUser == null) {
            return ok(JsonUtil.field("loggedIn", false));
        }
        return ok(JsonUtil.field("loggedIn", true) + "," + userFields(currentUser));
    }

    /** POST /api/companion/create  species (CAPYBARA/HIGHLAND/FROG/GHOST/SEAL), name */
    private String createCompanion(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        userManager.createCompanion(s, getParam(params, "species"), getParam(params, "name"));
        return ok("");
    }

    // ----- student game routes -----

    /** GET /api/status : companion, coins, day, streak, buffs */
    private String status() throws AuthException {
        Student s = requireStudent();
        String buffs = "{" + JsonUtil.field("xpBoost", s.hasXpBoost())
                + "," + JsonUtil.field("coinBoost", s.hasCoinBoost())
                + "," + JsonUtil.field("streakShield", s.hasStreakShield()) + "}";
        return ok(JsonUtil.fieldJson("companion", companionJson(s.getCompanion()))
                + "," + JsonUtil.field("coins", s.getCoins())
                + "," + JsonUtil.field("day", s.getDay())
                + "," + JsonUtil.field("todayMinutes", s.getTodayMinutes())
                + "," + JsonUtil.field("dailyLimit", GameEngine.MAX_DAY_MINUTES)
                + "," + JsonUtil.field("streak", s.getStreak())
                + "," + targetFields(s)
                + "," + JsonUtil.field("hasRecoveryCode", !s.getRecoveryHash().isEmpty())
                + "," + JsonUtil.fieldJson("buffs", buffs)
                + "," + restFields(s));
    }

    /**
     * The daily target and exam countdown for /api/status:
     * dailyTarget (0 = none), targetLeft, targetReached, targetBonus (coins), examInDays (-1 = none).
     * The rules live in Student (reachedTarget, getExamInDays).
     */
    private String targetFields(Student s) {
        int left = Math.max(0, s.getDailyTarget() - s.getTodayMinutes());
        return JsonUtil.field("dailyTarget", s.getDailyTarget())
                + "," + JsonUtil.field("targetLeft", left)
                + "," + JsonUtil.field("targetReached", s.reachedTarget())
                + "," + JsonUtil.field("targetBonus", Student.TARGET_BONUS_COINS)
                + "," + JsonUtil.field("examInDays", s.getExamInDays())
                + "," + JsonUtil.field("studyLevel", s.getStudyLevel());
    }

    /**
     * POST /api/profile  dailyTarget, studyLevel, examInDays
     * The answers from the questions after choosing a companion (all may be 0 / "" = skipped).
     */
    private String saveProfile(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        int target = toIntOrZero(getParam(params, "dailyTarget"), "Daily target");
        int examIn = toIntOrZero(getParam(params, "examInDays"), "Exam days");
        String theme = getParam(params, "theme");
        if (!theme.isEmpty()) {
            userManager.setTheme(s, theme);   // checked first, so a bad theme saves nothing
        }
        userManager.saveProfile(s, target, getParam(params, "studyLevel"), examIn);
        return ok("");
    }

    // ----- forgot password (forgot.html) -----

    /**
     * POST /api/password/recover  account (username), recoveryCode, newPassword
     * Resets a forgotten password with the recovery code. The old code is used up and a new one
     * is sent back (shown once). 5 wrong codes lock the account's reset for 15 minutes.
     */
    private String recoverPassword(String[][] params) throws InvalidInputException {
        String newPassword = getParam(params, "newPassword");
        userManager.checkPassword(newPassword);   // first, so a bad password does not count as a try
        String account = getParam(params, "account").trim();
        Student s = userManager.findStudent(account);
        // tries are counted per account name (lower case, so "Bob" and "bob" share the count)
        String key = account.toLowerCase();
        resets.checkNotLocked(key);
        if (s == null || !userManager.checkRecoveryCode(s, getParam(params, "recoveryCode"))) {
            resets.recoveryFailed(key);
            throw new InvalidInputException("Wrong username or recovery code.");   // same message either way
        }
        resets.recoveryOk(key);
        userManager.resetPassword(s, newPassword);
        String newCode = userManager.newRecoveryCode(s);
        sessions.removeOthers(s, "");   // every login of this account ends
        return ok(JsonUtil.field("message", "Password changed. You can log in with the new one now.")
                + "," + JsonUtil.field("recoveryCode", newCode));
    }

    /** POST /api/settings/recovery  password : makes a new recovery code (the old one stops working). */
    private String newRecoveryCode(String[][] params) throws AuthException {
        Student s = requireStudent();
        if (!s.checkPassword(getParam(params, "password"))) {
            throw new AuthException("Your current password is not correct.");
        }
        return ok(JsonUtil.field("message", "New recovery code made. The old one no longer works.")
                + "," + JsonUtil.field("recoveryCode", userManager.newRecoveryCode(s)));
    }

    // ----- settings page (settings.html) -----

    /** POST /api/settings/theme  theme (one of Student.THEMES) */
    private String saveTheme(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        userManager.setTheme(s, getParam(params, "theme"));
        return ok(JsonUtil.field("message", "Theme saved."));
    }

    /** POST /api/settings/password  oldPassword, newPassword */
    private String changePassword(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        userManager.changePassword(s, getParam(params, "oldPassword"), getParam(params, "newPassword"));
        sessions.removeOthers(s, currentSid);   // other browsers logged in as this user must log in again
        return ok(JsonUtil.field("message", "Password changed."));
    }

    /** POST /api/settings/goals  dailyTarget, studyLevel, examInDays (same rules as /api/profile) */
    private String saveGoals(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        int target = toIntOrZero(getParam(params, "dailyTarget"), "Daily target");
        int examIn = toIntOrZero(getParam(params, "examInDays"), "Exam days");
        userManager.saveProfile(s, target, getParam(params, "studyLevel"), examIn);
        return ok(JsonUtil.field("message", "Study goals saved."));
    }

    /** POST /api/settings/rename  name */
    private String renameCompanion(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        userManager.renameCompanion(s, getParam(params, "name"));
        return ok(JsonUtil.field("message", "Your companion is now called " + s.getCompanion().getName() + "."));
    }

    /** Like toInt, but an empty box means 0 (the question was skipped). */
    private int toIntOrZero(String text, String label) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }
        return toInt(text, label);
    }

    /**
     * The rest reminder for /api/status: needsRest, restMinutes and restLine.
     * The rule (REST_MINUTES or more today) lives in Student.needsRest();
     * the line is the companion's own (each companion says different things).
     */
    private String restFields(Student s) {
        boolean needsRest = s.needsRest();
        String restLine = "";
        if (needsRest && s.getCompanion() != null) {
            restLine = s.getCompanion().getRestLine();
        }
        return JsonUtil.field("needsRest", needsRest)
                + "," + JsonUtil.field("restMinutes", Student.REST_MINUTES)
                + "," + JsonUtil.field("restLine", restLine);
    }

    /**
     * POST /api/study/parse  text
     * If the AI fails (AIServiceException) or gives a bad answer (InvalidInputException),
     * the reply also has "fallback":true so the page shows the manual form instead.
     */
    private String parseStudy(String[][] params) throws AuthException {
        requireStudent();
        try {
            String[] parts = gameEngine.parseStudyText(getParam(params, "text"));
            if (parts == null || parts.length != 3) {
                throw new InvalidInputException("Could not understand the study record.");
            }
            // subject or minutes is "" when the sentence did not say it; the page then
            // leaves that box blank and the companion asks for it
            String minutes = parts[1].trim();
            String minutesJson = minutes.isEmpty()
                    ? JsonUtil.field("minutes", "")
                    : JsonUtil.field("minutes", toInt(minutes, "Minutes"));
            return ok(JsonUtil.field("subject", parts[0])
                    + "," + minutesJson
                    + "," + JsonUtil.field("mood", parts[2]));
        } catch (AIServiceException e) {
            return errorWithFallback(e);
        } catch (InvalidInputException e) {
            return errorWithFallback(e);
        }
    }

    /** POST /api/study/log  subject, minutes, mood */
    private String logStudy(String[][] params)
            throws AuthException, InvalidInputException, DailyLimitExceededException {
        Student s = requireStudent();
        int minutes = toInt(getParam(params, "minutes"), "Minutes");
        StudyResult result = gameEngine.logStudy(s, getParam(params, "subject"), minutes, getParam(params, "mood"));
        return studyResultJson(result);
    }

    /** POST /api/day/next */
    private String nextDay() throws AuthException {
        Student s = requireStudent();
        String message = gameEngine.nextDay(s);
        return ok(JsonUtil.field("message", message)
                + "," + JsonUtil.field("day", s.getDay())
                + "," + JsonUtil.field("streak", s.getStreak()));
    }

    /** GET /api/shop : the student's coins + every item for sale */
    private String shop() throws AuthException {
        Student s = requireStudent();
        return ok(JsonUtil.field("coins", s.getCoins())
                + "," + JsonUtil.fieldJson("items", itemsJson(shopManager.getItems(), false)));
    }

    /** POST /api/shop/buy  itemId */
    private String buy(String[][] params)
            throws AuthException, InsufficientCoinsException, InventoryFullException, InvalidInputException {
        Student s = requireStudent();
        String message = shopManager.buy(s, getParam(params, "itemId"));
        return ok(JsonUtil.field("message", message) + "," + JsonUtil.field("coins", s.getCoins()));
    }

    /** GET /api/inventory : bag capacity + items (each with its slot number, from 0) */
    private String inventory() throws AuthException {
        Student s = requireStudent();
        return ok(JsonUtil.field("capacity", Inventory.CAPACITY)
                + "," + JsonUtil.fieldJson("items", itemsJson(s.getInventory().getItems(), true)));
    }

    /** POST /api/inventory/use  slot (from 0) */
    private String useItem(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        int slot = toInt(getParam(params, "slot"), "Slot");
        return studyResultJson(gameEngine.useItem(s, slot));
    }

    /** GET /api/story : the student's unlocked chapters, in order */
    private String story() throws AuthException {
        Student s = requireStudent();
        StoryChapter[] chapters = storyManager.getChapters(s.getUsername());
        return ok(JsonUtil.fieldJson("chapters", chaptersJson(chapters)));
    }

    /**
     * GET /api/reports : every week from Week 1 to the current week, newest first,
     * plus currentWeek, today and daysToNextWeek (Next Day presses until the next week).
     * Each week: week, fromDay, toDay, minutes (total), subjects[], hasReport, updatedDay,
     * aiAvailable, canGenerate, reportText ("" if never written), filePath.
     * The rules (week days, once a day) live in ReportGenerator.
     */
    private String reports() throws AuthException {
        Student s = requireStudent();
        StudyLog[] logs = gameEngine.getAllLogs();
        int current = ReportGenerator.weekOf(s.getDay());
        String weeks = "[";
        for (int w = current; w >= 1; w--) {
            if (w < current) {
                weeks = weeks + ",";
            }
            weeks = weeks + weekJson(s, logs, w);
        }
        // Next Day presses until the next week starts (Day 17 -> Day 22 is 5)
        int daysToNextWeek = ReportGenerator.weekEnd(current) - s.getDay() + 1;
        return ok(JsonUtil.field("currentWeek", current)
                + "," + JsonUtil.field("today", s.getDay())
                + "," + JsonUtil.field("daysToNextWeek", daysToNextWeek)
                + "," + JsonUtil.fieldJson("weeks", weeks + "]"));
    }

    /**
     * POST /api/report/weekly  week (empty = the current week)
     * Writes or updates that week's report; the reply is the same week object as /api/reports.
     */
    private String weeklyReport(String[][] params) throws AuthException, InvalidInputException {
        Student s = requireStudent();
        StudyLog[] logs = gameEngine.getAllLogs();
        String weekText = getParam(params, "week");
        int week = weekText.trim().isEmpty() ? ReportGenerator.weekOf(s.getDay()) : toInt(weekText, "Week");
        reportGenerator.generateWeek(s, logs, week);
        return ok(JsonUtil.field("aiAvailable", reportGenerator.isLastAiAvailable())
                + "," + JsonUtil.fieldJson("week", weekJson(s, logs, week)));
    }

    /** One week for the Report page (see reports()). */
    private String weekJson(Student s, StudyLog[] logs, int week) {
        String user = s.getUsername();
        int updated = reportGenerator.getReportDay(user, week);
        String subjects = subjectsJson(reportGenerator.getWeekSubjects(s, logs, week),
                reportGenerator.getWeekMinutes(s, logs, week));
        return "{" + JsonUtil.field("week", week)
                + "," + JsonUtil.field("fromDay", ReportGenerator.weekStart(week))
                + "," + JsonUtil.field("toDay", ReportGenerator.weekEnd(week))
                + "," + JsonUtil.field("minutes", reportGenerator.getWeekTotalMinutes(s, logs, week))
                + "," + JsonUtil.fieldJson("subjects", subjects)
                + "," + JsonUtil.field("hasReport", updated > 0)
                + "," + JsonUtil.field("updatedDay", updated)
                + "," + JsonUtil.field("aiAvailable", reportGenerator.isReportAiAvailable(user, week))
                + "," + JsonUtil.field("canGenerate", reportGenerator.canGenerate(s, week))
                + "," + JsonUtil.field("reportText", reportGenerator.getReportText(user, week))
                + "," + JsonUtil.field("filePath", "reports/weekly_" + user + "_week" + week + ".txt") + "}";
    }

    // ----- admin routes -----

    /** POST /api/admin/items/add  type, name, price, valueOrEffect */
    private String addItem(String[][] params) throws AuthException, InvalidInputException {
        requireAdmin();
        // The form shows Name above Price, so an empty name is reported first.
        // (ShopManager checks the name too, but price must become an int before that call.)
        if (getParam(params, "name").trim().isEmpty()) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        int price = toInt(getParam(params, "price"), "Price");
        int countBefore = shopManager.getItems().length;
        shopManager.addItem(getParam(params, "type"), getParam(params, "name"), price,
                getParam(params, "valueOrEffect"));

        // addItem puts the new item at the end, so we can show its new ID
        ShopItem[] items = shopManager.getItems();
        String message = "Item added.";
        if (items.length > countBefore) {
            ShopItem added = items[items.length - 1];
            message = "Added " + added.getName() + " (" + added.getId() + ").";
        }
        return ok(JsonUtil.field("message", message));
    }

    /** POST /api/admin/items/delete  itemId */
    private String deleteItem(String[][] params) throws AuthException, InvalidInputException {
        requireAdmin();
        String itemId = getParam(params, "itemId");
        shopManager.removeItem(itemId);
        return ok(JsonUtil.field("message", "Removed " + itemId + " from the shop."));
    }

    /** GET /api/admin/students */
    private String students() throws AuthException {
        requireAdmin();
        Student[] all = userManager.getAllStudents();
        String array = "[";
        for (int i = 0; i < all.length; i++) {
            if (i > 0) {
                array = array + ",";
            }
            Student s = all[i];
            Companion c = s.getCompanion();
            // no companion yet -> companionName and species are "", level is 0 (contract)
            String companionName = "";
            String species = "";
            int level = 0;
            if (c != null) {
                companionName = c.getName();
                species = c.getSpecies();
                level = c.getLevel();
            }
            array = array + "{" + JsonUtil.field("username", s.getUsername())
                    + "," + JsonUtil.field("companionName", companionName)
                    + "," + JsonUtil.field("species", species)
                    + "," + JsonUtil.field("level", level)
                    + "," + JsonUtil.field("coins", s.getCoins())
                    + "," + JsonUtil.field("streak", s.getStreak())
                    + "," + JsonUtil.field("day", s.getDay()) + "}";
        }
        array = array + "]";
        return ok(JsonUtil.fieldJson("students", array));
    }

    // ----- login checks -----

    /** The logged-in student, or AuthException if nobody (or the admin) is logged in. */
    private Student requireStudent() throws AuthException {
        if (currentUser == null) {
            throw new AuthException("Please log in first.");
        }
        if (!(currentUser instanceof Student)) {
            throw new AuthException("Please log in with a student account.");
        }
        return (Student) currentUser;
    }

    /** AuthException unless the admin is logged in. */
    private void requireAdmin() throws AuthException {
        if (currentUser == null) {
            throw new AuthException("Please log in first.");
        }
        if (!(currentUser instanceof Admin)) {
            throw new AuthException("Only the admin can do this.");
        }
    }

    // ----- JSON building helpers -----

    /** {"ok":true,<fields>} */
    private String ok(String fields) {
        if (fields.equals("")) {
            return "{\"ok\":true}";
        }
        return "{\"ok\":true," + fields + "}";
    }

    /** Same as JsonUtil.error(e) plus "fallback":true (used by /api/study/parse). */
    private String errorWithFallback(Exception e) {
        return "{" + JsonUtil.field("ok", false)
                + "," + JsonUtil.field("error", e.getClass().getSimpleName())
                + "," + JsonUtil.field("message", e.getMessage())
                + "," + JsonUtil.field("fallback", true) + "}";
    }

    /** role, username, hasCompanion (used by /api/login and /api/me) */
    private String userFields(User user) {
        boolean hasCompanion = false;
        boolean onboarded = true;   // admins have no questions to answer
        String theme = Student.THEMES[0];   // admins see the default theme
        if (user instanceof Student) {
            hasCompanion = ((Student) user).getCompanion() != null;
            onboarded = ((Student) user).isOnboarded();
            theme = ((Student) user).getTheme();
        }
        return JsonUtil.field("role", user.getRole())
                + "," + JsonUtil.field("username", user.getUsername())
                + "," + JsonUtil.field("hasCompanion", hasCompanion)
                + "," + JsonUtil.field("onboarded", onboarded)
                + "," + JsonUtil.field("theme", theme);
    }

    /** The companion object for /api/status, or null if the student has none yet. */
    private String companionJson(Companion c) {
        if (c == null) {
            return "null";
        }
        return "{" + JsonUtil.field("name", c.getName())
                + "," + JsonUtil.field("species", c.getSpecies())
                + "," + JsonUtil.field("level", c.getLevel())
                + "," + JsonUtil.field("stage", c.getStage())
                + "," + JsonUtil.field("stageName", c.getStageName())
                + "," + JsonUtil.field("totalXp", c.getTotalXp())
                + "," + JsonUtil.field("xpIntoLevel", c.getXpIntoLevel())
                + "," + JsonUtil.field("xpToNext", c.getXpToNextLevel()) + "}";
    }

    /**
     * JSON array of items. withSlot = true adds "slot" (the bag position, from 0),
     * used by /api/inventory so the page sends back the right slot number.
     */
    private String itemsJson(ShopItem[] items, boolean withSlot) {
        String array = "[";
        for (int i = 0; i < items.length; i++) {
            if (i > 0) {
                array = array + ",";
            }
            array = array + "{";
            if (withSlot) {
                array = array + JsonUtil.field("slot", i) + ",";
            }
            array = array + JsonUtil.field("id", items[i].getId())
                    + "," + JsonUtil.field("type", items[i].getType())
                    + "," + JsonUtil.field("name", items[i].getName())
                    + "," + JsonUtil.field("price", items[i].getPrice())
                    + "," + JsonUtil.field("effectText", items[i].getEffectText()) + "}";
        }
        return array + "]";
    }

    /** JSON array of story chapters. */
    private String chaptersJson(StoryChapter[] chapters) {
        String array = "[";
        if (chapters != null) {
            for (int i = 0; i < chapters.length; i++) {
                if (i > 0) {
                    array = array + ",";
                }
                array = array + "{" + JsonUtil.field("chapterNo", chapters[i].getChapterNo())
                        + "," + JsonUtil.field("level", chapters[i].getLevel())
                        + "," + JsonUtil.field("text", chapters[i].getText())
                        + "," + JsonUtil.field("fromAI", chapters[i].isFromAI()) + "}";
            }
        }
        return array + "]";
    }

    /** The full StudyResult reply for /api/study/log and /api/inventory/use. */
    private String studyResultJson(StudyResult r) {
        return ok(JsonUtil.field("message", r.getMessage())
                + "," + JsonUtil.field("xpEarned", r.getXpEarned())
                + "," + JsonUtil.field("coinsEarned", r.getCoinsEarned())
                + "," + JsonUtil.field("leveledUp", r.isLeveledUp())
                + "," + JsonUtil.field("newLevel", r.getNewLevel())
                + "," + JsonUtil.field("evolved", r.isEvolved())
                + "," + JsonUtil.field("newStageName", r.getNewStageName())
                + "," + JsonUtil.field("reaction", r.getReaction())
                + "," + JsonUtil.field("aiAvailable", r.isAiAvailable())
                + "," + JsonUtil.field("targetBonus", r.getTargetBonus())
                + "," + JsonUtil.fieldJson("newChapters", chaptersJson(r.getNewChapters()))
                + "," + JsonUtil.fieldJson("breakdown", breakdownJson(r)));
    }

    /**
     * Each part of the XP formula, so the page can show how the XP was worked out:
     * {"baseXp":12,"mood":1.2,"species":1.2,"streak":1.1,"buff":1.0}.
     * GameEngine.logStudy fills these in; useItem leaves them all 0.
     */
    private String breakdownJson(StudyResult r) {
        return "{" + JsonUtil.field("baseXp", r.getBaseXp())
                + "," + JsonUtil.field("mood", r.getMoodMultiplier())
                + "," + JsonUtil.field("species", r.getSpeciesMultiplier())
                + "," + JsonUtil.field("streak", r.getStreakMultiplier())
                + "," + JsonUtil.field("buff", r.getBuffMultiplier()) + "}";
    }

    /**
     * This week's minutes per subject for the report bars:
     * [{"name":"Java","minutes":180}, ...], most minutes first (ReportGenerator sorts them).
     * The two arrays should have the same length; if they ever don't, only the
     * shorter length is used so a bad pair can never crash the server.
     */
    private String subjectsJson(String[] names, int[] minutes) {
        if (names == null || minutes == null) {
            return "[]";
        }
        int count = Math.min(names.length, minutes.length);
        String array = "[";
        for (int i = 0; i < count; i++) {
            if (i > 0) {
                array = array + ",";
            }
            array = array + "{" + JsonUtil.field("name", names[i])
                    + "," + JsonUtil.field("minutes", minutes[i]) + "}";
        }
        return array + "]";
    }

    // ----- request helpers -----

    /** Reads the whole request body as UTF-8 text. */
    private String readBody(HttpExchange exchange) throws IOException {
        // readAllBytes gives a plain byte[] (an array, not a Collection)
        byte[] bytes = exchange.getRequestBody().readAllBytes();
        return new String(bytes, StandardCharsets.UTF_8);
    }

    /**
     * Turns a form body like "username=ali&password=a%26b" into
     * {{"username","ali"}, {"password","a&b"}}.
     * URLDecoder turns the browser's %XX codes (and + for space) back into normal text.
     */
    private String[][] parseParams(String body) throws InvalidInputException {
        if (body.equals("")) {
            return new String[0][2];
        }
        String[] pairs = body.split("&");
        String[][] params = new String[pairs.length][2];
        for (int i = 0; i < pairs.length; i++) {
            String[] keyValue = pairs[i].split("=", 2);   // 2 = split at the first '=' only
            try {
                params[i][0] = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                if (keyValue.length == 2) {
                    params[i][1] = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                } else {
                    params[i][1] = "";
                }
            } catch (IllegalArgumentException e) {
                // a broken %XX code in the request
                throw new InvalidInputException("The request data is not valid.");
            }
        }
        return params;
    }

    /** Value of one parameter (linear search). A missing parameter gives "" (never null). */
    private String getParam(String[][] params, String name) {
        for (int i = 0; i < params.length; i++) {
            if (params[i][0].equals(name)) {
                return params[i][1];
            }
        }
        return "";
    }

    /** Text -> int. Not a number -> InvalidInputException, e.g. "Minutes must be a number." */
    private int toInt(String text, String label) throws InvalidInputException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a number.");
        }
    }

    /** True for our 6 custom exceptions (FRAMEWORK.md section 5.3). */
    private boolean isGameException(Exception e) {
        return e instanceof AuthException
                || e instanceof InvalidInputException
                || e instanceof AIServiceException
                || e instanceof DailyLimitExceededException
                || e instanceof InsufficientCoinsException
                || e instanceof InventoryFullException;
    }

    /** FRAMEWORK.md 6.1: save all data files, in this order. */
    private void saveEverything() {
        userManager.saveAll();
        shopManager.saveAll(userManager);
        gameEngine.saveLogs();
        storyManager.saveAll();
        reportGenerator.saveAll();
    }

    // =====================================================================
    //  Response helpers
    // =====================================================================

    /** Sends a JSON reply: HTTP 200, UTF-8. */
    private void sendJson(HttpExchange exchange, String json) {
        if (replyCookie != null) {
            exchange.getResponseHeaders().add("Set-Cookie", replyCookie);
            replyCookie = null;
        }
        // API replies are about one person: never keep them in a shared cache
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        sendBytes(exchange, 200, "application/json; charset=utf-8", json.getBytes(StandardCharsets.UTF_8));
    }

    /** Sends a short plain-text reply (used for 404 / 403 / 405 on static files). */
    private void sendText(HttpExchange exchange, int code, String text) {
        sendBytes(exchange, code, "text/plain; charset=utf-8", text.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Writes the status code, headers and body, then closes the exchange.
     * A HEAD request asks for the headers only, so no body is sent.
     * If the browser has already gone away, the IOException is ignored.
     */
    private void sendBytes(HttpExchange exchange, int code, String contentType, byte[] body) {
        boolean headOnly = exchange.getRequestMethod().equals("HEAD");
        try {
            exchange.getResponseHeaders().set("Content-Type", contentType);
            // no-cache: the browser always checks with us again, so it never shows old data or old pages
            // (API replies already set no-store in sendJson: that one stays)
            if (!exchange.getResponseHeaders().containsKey("Cache-Control")) {
                exchange.getResponseHeaders().set("Cache-Control", "no-cache");
            }
            if (headOnly) {
                exchange.sendResponseHeaders(code, -1);   // -1 = no body
            } else {
                exchange.sendResponseHeaders(code, body.length);
                OutputStream out = exchange.getResponseBody();
                out.write(body);
                out.close();
            }
        } catch (IOException e) {
            // the browser closed the connection; nothing to do
        } finally {
            exchange.close();
        }
    }

    // =====================================================================
    //  Static files (web/)
    // =====================================================================

    /** Sends one file from web/. "/" means web/index.html. */
    private void handleStatic(HttpExchange exchange) {
        try {
            String method = exchange.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) {
                sendText(exchange, 405, "Method not allowed");
                return;
            }

            String path = exchange.getRequestURI().getPath();
            // safety: ".." could climb out of web/ and read other files (e.g. config.txt)
            if (path.indexOf("..") >= 0 || path.indexOf('\\') >= 0 || path.indexOf(':') >= 0) {
                sendText(exchange, 403, "Forbidden");
                return;
            }
            if (path.equals("/")) {
                path = "/index.html";
            }

            File file = new File(WEB_FOLDER + path);
            if (file.isDirectory()) {
                file = new File(file, "index.html");
            }
            if (!file.isFile()) {
                sendText(exchange, 404, "Not found: " + path);
                return;
            }

            // Files.readAllBytes gives a plain byte[] (an array, not a Collection)
            byte[] bytes = Files.readAllBytes(file.toPath());
            sendBytes(exchange, 200, contentType(file.getName()), bytes);
        } catch (Exception e) {
            e.printStackTrace();
            sendText(exchange, 500, "Server error");
        }
    }

    /** Content-Type from the file extension, so the browser knows what the file is. */
    private String contentType(String fileName) {
        String name = fileName.toLowerCase();
        if (name.endsWith(".html")) {
            return "text/html; charset=utf-8";
        } else if (name.endsWith(".css")) {
            return "text/css; charset=utf-8";
        } else if (name.endsWith(".js")) {
            return "text/javascript; charset=utf-8";
        } else if (name.endsWith(".svg")) {
            return "image/svg+xml";
        } else if (name.endsWith(".png")) {
            return "image/png";
        } else if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        } else if (name.endsWith(".gif")) {
            return "image/gif";
        } else if (name.endsWith(".webp")) {
            return "image/webp";
        } else if (name.endsWith(".ico")) {
            return "image/x-icon";
        } else if (name.endsWith(".woff2")) {
            return "font/woff2";
        } else if (name.endsWith(".woff")) {
            return "font/woff";
        } else if (name.endsWith(".ttf")) {
            return "font/ttf";
        } else if (name.endsWith(".json")) {
            return "application/json; charset=utf-8";
        } else if (name.endsWith(".txt")) {
            return "text/plain; charset=utf-8";
        }
        return "application/octet-stream";
    }
}
