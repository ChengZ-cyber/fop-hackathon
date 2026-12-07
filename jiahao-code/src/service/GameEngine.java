package service;

import exception.AIServiceException;
import exception.DailyLimitExceededException;
import exception.InvalidInputException;
import model.*;

/** Core game rules: study logging, XP/coins, level up, days, items. Arrays only, no Collections. */
public class GameEngine {
    public static final int DAILY_LIMIT = 240;
    private static final int LEVEL_UP_COINS = 20;
    private static final String LOG_FILE = "data/study_logs.txt";

    private StudyLog[] logs = new StudyLog[2000];
    private int logCount = 0;
    private AIHelper ai;
    private StoryManager storyManager;

    public GameEngine(AIHelper ai, StoryManager storyManager) {
        this.ai = ai;
        this.storyManager = storyManager;
    }

    // ---------------------------------------------------------------- parse

    /** Ask AI to turn free text into {subject, minutes, mood}. AIServiceException is NOT caught. */
    public String[] parseStudyText(String text) throws InvalidInputException, AIServiceException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException("Please describe what you studied.");
        }
        String prompt = "Extract the study details from the text below. Reply with exactly ONE line in the format "
                + "subject|minutes|mood. mood must be HAPPY, NORMAL or TIRED. minutes must be a whole number. "
                + "No other text.\nText: " + text;
        String reply = ai.ask("PARSE", prompt);
        String bad = "AI reply was not in the expected format.";
        if (reply == null) throw new InvalidInputException(bad);

        String[] p = reply.trim().split("\\|", -1);
        if (p.length != 3) throw new InvalidInputException(bad);
        String subject = p[0].trim();
        String minStr = p[1].trim();
        String mood = p[2].trim().toUpperCase();
        if (subject.isEmpty()) throw new InvalidInputException(bad);
        int minutes;
        try {
            minutes = Integer.parseInt(minStr);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(bad);
        }
        if (minutes < 1 || minutes > DAILY_LIMIT || !validMood(mood)) throw new InvalidInputException(bad);
        return new String[] { subject, String.valueOf(minutes), mood };
    }

    // ------------------------------------------------------------- logStudy

    public StudyResult logStudy(Student s, String subject, int minutes, String mood)
            throws InvalidInputException, DailyLimitExceededException {
        Companion c = s.getCompanion();
        if (c == null) throw new InvalidInputException("You need a companion first.");
        if (subject == null || subject.trim().isEmpty() || subject.contains("|")) {
            throw new InvalidInputException("Subject cannot be empty or contain '|'.");
        }
        if (minutes < 1 || minutes > DAILY_LIMIT) {
            throw new InvalidInputException("Minutes must be between 1 and " + DAILY_LIMIT + ".");
        }
        if (mood == null) throw new InvalidInputException("Mood must be HAPPY, NORMAL or TIRED.");
        mood = mood.trim().toUpperCase();
        if (!validMood(mood)) throw new InvalidInputException("Mood must be HAPPY, NORMAL or TIRED.");
        subject = subject.trim();

        int remaining = DAILY_LIMIT - s.getTodayMinutes();
        if (minutes > remaining) {
            throw new DailyLimitExceededException("You can only study " + Math.max(0, remaining) + " more minutes today.");
        }

        // XP (see FRAMEWORK.md section 3) and coins
        int xp = calcXp(s, c, minutes, mood);
        int coins = minutes / 10;
        if (s.hasCoinBoost()) coins *= 2;

        int oldLevel = c.getLevel();
        int oldStage = c.getStage();
        c.addXp(xp);
        int newLevel = c.getLevel();
        int levelsGained = Math.max(0, newLevel - oldLevel);
        int coinsEarned = coins + levelsGained * LEVEL_UP_COINS;

        // buffs are used up (shield stays)
        s.setXpBoost(false);
        s.setCoinBoost(false);

        s.setTodayMinutes(s.getTodayMinutes() + minutes);
        s.addCoins(coinsEarned);
        if (logCount >= logs.length) throw new InvalidInputException("Study log storage is full.");
        logs[logCount++] = new StudyLog(s.getUsername(), s.getDay(), subject, minutes, mood, xp, coinsEarned);

        StudyResult r = new StudyResult();
        r.setAiAvailable(true);

        // companion reaction
        String prompt = c.getPersonality() + " You are a study companion. The student just studied " + subject
                + " for " + minutes + " minutes and feels " + mood + ". Reply in 1-2 short sentences, in character.";
        try {
            r.setReaction(ai.ask("REACTION", prompt).trim());
        } catch (AIServiceException e) {
            r.setReaction(c.getFallbackLine());
            r.setAiAvailable(false);
        }

        fillLevelInfo(s, r, oldLevel, newLevel, oldStage, subject);
        r.setXpEarned(xp);
        r.setCoinsEarned(coinsEarned);
        r.setMessage("+" + xp + " XP, +" + coinsEarned + " coins");
        return r;
    }

    /** XP = round(base x mood x species x streak x buff). Constants per FRAMEWORK.md section 3. */
    private int calcXp(Student s, Companion c, int minutes, String mood) {
        double base = minutes * 0.25;                       // TODO verify against FRAMEWORK.md
        double moodMul = 1.0;                               // TODO verify
        if (mood.equals("HAPPY")) {
            moodMul = 1.2;
        } else if (mood.equals("TIRED")) {
            moodMul = 0.8;
        }
        double species = c.getSpeciesMultiplier(minutes, mood);
        double streakMul = 1.0 + 0.01 * s.getStreak();      // TODO verify
        double buff = 1.0;                                  // TODO verify
        if (s.hasXpBoost()) {
            buff = 2.0;
        }
        return (int) Math.round(base * moodMul * species * streakMul * buff);
    }

    /** Shared by logStudy and useItem: level-up flags + story generation. */
    private void fillLevelInfo(Student s, StudyResult r, int oldLevel, int newLevel, int oldStage, String subjects) {
        Companion c = s.getCompanion();
        StoryChapter[] none = new StoryChapter[0];
        r.setNewChapters(none);
        if (newLevel > oldLevel) {
            r.setLeveledUp(true);
            r.setNewLevel(newLevel);
            if (c.getStage() != oldStage) {
                r.setEvolved(true);
                r.setNewStageName(c.getStageName());
            }
            StoryChapter[] made = storyManager.generateChapters(s, oldLevel + 1, newLevel, subjects);
            r.setNewChapters(made);
            for (int i = 0; i < made.length; i++) {
                if (!made[i].isFromAI()) r.setAiAvailable(false);
            }
        }
    }

    // --------------------------------------------------------------- nextDay

    public String nextDay(Student s) {
        String msg;
        if (s.getTodayMinutes() > 0) {
            // studied today: streak goes up
            s.setStreak(s.getStreak() + 1);
            msg = "Day " + (s.getDay() + 1) + " begins. Streak: " + s.getStreak() + " days!";
        } else if (s.hasStreakShield()) {
            // missed a day but the shield protects the streak (shield is used up)
            s.setStreakShield(false);
            msg = "You missed a day, but your Streak Charm protected your " + s.getStreak() + "-day streak.";
        } else {
            // missed a day with no shield: streak resets
            s.setStreak(0);
            msg = "You missed a day. Your streak was reset.";
        }
        s.setDay(s.getDay() + 1);
        s.setTodayMinutes(0);
        return msg;
    }

    // --------------------------------------------------------------- useItem

    public StudyResult useItem(Student s, int slot) throws InvalidInputException {
        Companion c = s.getCompanion();
        if (c == null) throw new InvalidInputException("You need a companion first.");
        ShopItem[] items = s.getInventory().getItems();
        if (slot < 0 || slot >= items.length) throw new InvalidInputException("That inventory slot does not exist.");

        int oldLevel = c.getLevel();
        int oldStage = c.getStage();
        int oldXp = c.getXp();

        String msg = items[slot].use(s);   // use first: if it throws, the item stays in the bag
        s.getInventory().remove(slot);

        int newLevel = c.getLevel();
        int gained = Math.max(0, newLevel - oldLevel);
        int bonus = gained * LEVEL_UP_COINS;
        if (bonus > 0) {
            s.addCoins(bonus);
            msg = msg + " (+" + bonus + " coins for leveling up)";
        }

        StudyResult r = new StudyResult();
        r.setAiAvailable(true);
        fillLevelInfo(s, r, oldLevel, newLevel, oldStage, recentSubjects(s.getUsername()));
        r.setXpEarned(c.getXp() - oldXp);
        r.setCoinsEarned(bonus);
        r.setReaction("");
        r.setMessage(msg);
        return r;
    }

    // ------------------------------------------------------------------ logs

    public StudyLog[] getAllLogs() {
        StudyLog[] out = new StudyLog[logCount];   // exact-length copy
        for (int i = 0; i < logCount; i++) {
            out[i] = logs[i];
        }
        return out;
    }

    /** Load data/study_logs.txt. Bad lines are skipped, never crashes. */
    public void loadLogs() {
        logs = new StudyLog[2000];
        logCount = 0;
        String[] lines = FileManager.readLines(LOG_FILE);
        if (lines == null) return;
        for (int i = 0; i < lines.length && logCount < logs.length; i++) {
            String[] p = lines[i].split("\\|", -1);
            if (p.length != 7) continue;
            try {
                logs[logCount++] = new StudyLog(p[0], Integer.parseInt(p[1].trim()), p[2],
                        Integer.parseInt(p[3].trim()), p[4], Integer.parseInt(p[5].trim()),
                        Integer.parseInt(p[6].trim()));
            } catch (NumberFormatException e) {
                // skip bad line
            }
        }
    }

    public void saveLogs() {
        String[] lines = new String[logCount];
        for (int i = 0; i < logCount; i++) lines[i] = logs[i].toFileLine();
        FileManager.writeLines(LOG_FILE, lines);
    }

    // --------------------------------------------------------------- helpers

    private boolean validMood(String m) {
        return m.equals("HAPPY") || m.equals("NORMAL") || m.equals("TIRED");
    }

    /** Subjects of this student's last 3 logs, comma separated (used in story prompts). */
    private String recentSubjects(String username) {
        String out = "";
        int found = 0;
        for (int i = logCount - 1; i >= 0 && found < 3; i--) {
            if (logs[i].getUsername().equals(username)) {
                if (found > 0) {
                out += ", ";
            }
            out += logs[i].getSubject();
                found++;
            }
        }
        if (found == 0) {
            return "general studying";
        }
        return out;
    }
}
