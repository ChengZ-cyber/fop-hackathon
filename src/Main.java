import ai.AIHelper;
import java.awt.Desktop;
import java.net.URI;
import service.FileManager;
import service.GameEngine;
import service.ReportGenerator;
import service.ShopManager;
import service.StoryManager;
import service.UserManager;
import web.ApiServer;

/**
 * Program entry: prepares the data files, loads everything into memory,
 * starts the web server and opens the browser.
 * Run from the project root (the folder with seed/ and web/):
 *     java -cp out Main
 * Add --no-browser to start without opening the browser.
 * Owner: Cheng
 */
public class Main {

    /** Port when nothing else is set (on a server: the PORT environment variable or PORT= in config.txt). */
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        // System.getenv reads an environment variable (beyond the course): hosting sites use PORT
        String portText = System.getenv("PORT");
        if (portText == null || portText.trim().isEmpty()) {
            portText = readConfig("PORT");
        }
        if (!portText.trim().isEmpty()) {
            try {
                port = Integer.parseInt(portText.trim());
            } catch (NumberFormatException e) {
                System.out.println("PORT is not a number (" + portText + "), using " + DEFAULT_PORT + ".");
            }
        }

        // 1. data/ files that are missing are copied from seed/ (never overwrites saves)
        FileManager.ensureDataFiles();

        // 2. create the backend objects
        AIHelper ai = new AIHelper("config.txt");
        UserManager userManager = new UserManager();
        ShopManager shopManager = new ShopManager();
        StoryManager storyManager = new StoryManager(ai);
        GameEngine gameEngine = new GameEngine(storyManager, ai);
        ReportGenerator reportGenerator = new ReportGenerator(ai);

        // 3. load order: FRAMEWORK.md section 6.1
        //    (shop must load after users, because it puts items into each student's bag)
        userManager.loadAll();
        shopManager.loadAll(userManager);
        gameEngine.loadLogs();
        storyManager.loadAll();
        reportGenerator.loadAll();   // saved weekly reports (data/reports.txt)

        // The seed admin password (admin123) is public in the repo. Online, set your own:
        // ADMIN_PASSWORD=... in config.txt replaces it every time StudyPal starts.
        String adminPassword = readConfig("ADMIN_PASSWORD");
        if (!adminPassword.isEmpty()) {
            userManager.setAdminPassword(adminPassword);
        }

        // 4. start the web server (stops the program with a clear message if the port is taken)
        ApiServer server = new ApiServer(userManager, shopManager, gameEngine, storyManager, reportGenerator);
        server.setSecureCookies(readConfig("COOKIE_SECURE").equalsIgnoreCase("true"));
        server.start(port);

        String url = "http://localhost:" + port;
        System.out.println("StudyPal is running at " + url);
        if (ai.getApiKey() == null || ai.getApiKey().trim().equals("")) {
            System.out.println("Note: no API key in config.txt - AI features will use offline content.");
        }
        System.out.println("Press Ctrl+C in this window to stop.");

        // 5. open the browser, unless started with --no-browser
        boolean openBrowser = true;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--no-browser")) {
                openBrowser = false;
            }
        }
        if (openBrowser) {
            openBrowser(url);
        }
    }

    /**
     * Opens the URL in the default browser.
     * Desktop is a JDK class that talks to the operating system (open files, browser...).
     * Some computers do not support it; then we only print the URL and never crash.
     */
    private static void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                System.out.println("Open " + url + " in your browser.");
            }
        } catch (Exception e) {
            System.out.println("Could not open the browser automatically. Open " + url + " yourself.");
        }
    }

    /**
     * One value from config.txt ("KEY=value" lines; # starts a comment), or "" if missing.
     * AIHelper reads the AI keys itself; this is for the server settings (PORT, ADMIN_PASSWORD).
     */
    private static String readConfig(String key) {
        String[] lines = FileManager.readLines("config.txt");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith(key + "=")) {
                return line.substring(key.length() + 1).trim();
            }
        }
        return "";
    }

}
