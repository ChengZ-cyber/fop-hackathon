package service;

import ai.AIHelper;
import exception.AIServiceException;
import exception.DailyLimitExceededException;
import exception.InvalidInputException;
import model.Companion;
import model.ShopItem;
import model.StoryChapter;
import model.StudyLog;
import model.StudyResult;
import model.Student;

/**
 * Game rules: XP, logging study, next day, using items, AI study parsing.
 * Owner: Jiahao
 */
public class GameEngine {

    /**
     * There is no study limit per day any more (students set their own daily target).
     * A day still only has 24 hours, so more than this in one day is refused.
     */
    public static final int MAX_DAY_MINUTES = 24 * 60;

    private StoryManager storyManager;
    private AIHelper ai;
    // Study logs: plain array + counter (no Collections). Capacity from FRAMEWORK.md section 12.
    private static final int MAX_LOGS = 2000;
    private static final int LEVEL_UP_COINS = 20;
    private static final String LOGS_FILE = "data/study_logs.txt";
    private StudyLog[] logs = new StudyLog[MAX_LOGS];
    private int logCount = 0;

    public GameEngine(StoryManager storyManager, AIHelper ai) {
        this.storyManager = storyManager;
        this.ai = ai;
    }

    /**
     * Returns {subject, minutes, mood}.
     * subject or minutes is "" when the message does not say it (e.g. "one hour" has no
     * subject), so the page can ask the student instead of using a made-up value.
     */
    public String[] parseStudyText(String text) throws AIServiceException, InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException("Study text cannot be empty.");
        }
        String prompt = "Read the student's message and reply with ONE line only, in the format "
                + "subject|minutes|mood. minutes must be a whole number from 1 to 240. "
                + "mood must be exactly one of HAPPY, NORMAL, TIRED (NORMAL if the message does not say). "
                + "If the message does not name a subject, leave subject empty; never guess one. "
                + "If it does not say how long, leave minutes empty. "
                + "Example for \"one hour, feeling good\": |60|HAPPY. "
                + "No extra words, no quotes. Message: " + text;
        // AIServiceException is NOT caught: ApiServer turns it into fallback:true
        String reply = ai.ask("PARSE", prompt);

        String bad = "Could not find a study session in that sentence.";
        if (reply == null) {
            throw new InvalidInputException(bad);
        }
        String[] parts = reply.trim().split("\\|", -1);   // -1 keeps empty trailing parts
        if (parts.length != 3) {
            throw new InvalidInputException(bad);
        }
        String subject = parts[0].trim();
        String mood = parts[2].trim().toUpperCase();
        if (isPlaceholder(subject)) {
            subject = "";   // the AI sometimes writes "General" or "Unknown" instead of leaving it empty
        }
        String minutesText = parts[1].trim();
        if (!minutesText.isEmpty()) {
            int minutes;
            try {
                minutes = Integer.parseInt(minutesText);
            } catch (NumberFormatException e) {
                throw new InvalidInputException(bad);
            }
            if (minutes < 1 || minutes > 240) {
                throw new InvalidInputException(bad);
            }
            minutesText = String.valueOf(minutes);
        }
        if (mood.isEmpty()) {
            mood = "NORMAL";
        }
        if (!isValidMood(mood)) {
            throw new InvalidInputException(bad);
        }
        // The daily limit is NOT checked here (logStudy does that)
        return new String[] { subject, minutesText, mood };
    }

    /** True for words that mean "no subject given", e.g. "General", "unknown", "N/A". */
    private boolean isPlaceholder(String subject) {
        String[] words = { "general", "unknown", "none", "n/a", "na", "-", "study", "studying", "subject" };
        for (int i = 0; i < words.length; i++) {
            if (subject.equalsIgnoreCase(words[i])) {
                return true;
            }
        }
        return false;
    }

    public StudyResult logStudy(Student s, String subject, int minutes, String mood)
            throws InvalidInputException, DailyLimitExceededException {
        Companion c = s.getCompanion();
        if (c == null) {
            throw new InvalidInputException("You need a companion before you can study.");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new InvalidInputException("Subject cannot be empty.");
        }
        subject = subject.trim();
        if (subject.indexOf('|') >= 0 || subject.indexOf('\n') >= 0 || subject.indexOf('\r') >= 0) {
            throw new InvalidInputException("Subject cannot contain '|' or line breaks.");
        }
        if (minutes < 1 || minutes > 240) {
            throw new InvalidInputException("Minutes must be between 1 and 240.");
        }
        if (mood == null) {
            throw new InvalidInputException("Mood must be HAPPY, NORMAL or TIRED.");
        }
        mood = mood.trim().toUpperCase();
        if (!isValidMood(mood)) {
            throw new InvalidInputException("Mood must be HAPPY, NORMAL or TIRED.");
        }
        // Check this BEFORE changing anything so a failure never leaves a half-updated student
        if (logCount >= MAX_LOGS) {
            throw new InvalidInputException("The study log is full.");
        }

        // A day only has 24 hours
        int remaining = MAX_DAY_MINUTES - s.getTodayMinutes();
        if (minutes > remaining) {
            throw new DailyLimitExceededException("A day only has 24 hours. You can log at most "
                    + Math.max(0, remaining) + " more minutes today.");
        }

        // XP = round(base x mood x species x streak x buff)
        // Each part is kept in its own variable so it can also be sent to the web page
        int base = baseXp(minutes);
        double moodX = moodMultiplier(mood);
        double speciesX = c.getSpeciesMultiplier(minutes, mood);   // each companion has its own (polymorphism)
        double streakX = streakMultiplier(s.getStreak());
        double buffX = s.hasXpBoost() ? xpBoostMultiplier() : 1.0;
        int xp = (int) Math.round(base * moodX * speciesX * streakX * buffX);

        // Study coins: 1 per 10 minutes, doubled by COIN_BOOST
        int studyCoins = minutes / 10;
        if (s.hasCoinBoost()) {
            studyCoins = studyCoins * 2;
        }

        // Add XP, then +20 coins per level gained (NOT doubled by COIN_BOOST)
        int oldLevel = c.getLevel();
        int oldStage = c.getStage();
        c.addXp(xp);
        int newLevel = c.getLevel();
        int levelsGained = Math.max(0, newLevel - oldLevel);
        int coinsEarned = studyCoins + levelsGained * LEVEL_UP_COINS;

        // Use up XP_BOOST and COIN_BOOST (STREAK_SHIELD is left alone)
        s.setXpBoost(false);
        s.setCoinBoost(false);

        s.setTodayMinutes(s.getTodayMinutes() + minutes);

        // Daily target bonus: paid once, the first time today's minutes reach the target
        int targetBonus = 0;
        if (s.reachedTarget() && !s.isTargetBonusGiven()) {
            targetBonus = Student.TARGET_BONUS_COINS;
            s.setTargetBonusGiven(true);
            coinsEarned += targetBonus;
        }

        s.addCoins(coinsEarned);
        logs[logCount] = new StudyLog(s.getUsername(), s.getDay(), subject, minutes,
                mood, xp, coinsEarned);
        logCount++;

        StudyResult result = new StudyResult();
        result.setAiAvailable(true);
        // XP breakdown for the web page (useItem leaves these at 0)
        result.setBaseXp(base);
        result.setMoodMultiplier(moodX);
        result.setSpeciesMultiplier(speciesX);
        result.setStreakMultiplier(streakX);
        result.setBuffMultiplier(buffX);

        // Companion reaction (fallback line if the AI fails)
        String reaction;
        try {
            String prompt = c.getPersonality() + " The student just studied " + subject
                    + " for " + minutes + " minutes and feels " + mood
                    + "." + s.profileForAI()
                    + " React in 1-2 short sentences, in character.";
            if (targetBonus > 0) {
                prompt = prompt + " This session just reached their daily target of "
                        + s.getDailyTarget() + " minutes, so celebrate that.";
            }
            // todayMinutes already includes this log, so the log that reaches
            // Student.REST_MINUTES also gets the reminder
            if (s.needsRest()) {
                prompt = prompt + " The student has studied a lot today, so also remind them to take a short break.";
            }
            reaction = ai.ask("REACTION", prompt);
            if (reaction == null || reaction.trim().isEmpty()) {
                reaction = c.getFallbackLine();
                result.setAiAvailable(false);
            }
        } catch (AIServiceException e) {
            reaction = c.getFallbackLine();
            result.setAiAvailable(false);
        }

        // One story chapter per level gained
        if (levelsGained > 0) {
            StoryChapter[] chapters = storyManager.generateChapters(s, oldLevel + 1, newLevel,
                    recentSubjects(s.getUsername(), subject));
            for (int i = 0; i < chapters.length; i++) {
                if (!chapters[i].isFromAI()) {
                    result.setAiAvailable(false);
                }
            }
            result.setNewChapters(chapters);
        }

        result.setMessage("+" + xp + " XP, +" + coinsEarned + " coins");
        result.setXpEarned(xp);
        result.setCoinsEarned(coinsEarned);
        result.setLeveledUp(levelsGained > 0);
        result.setNewLevel(newLevel);
        boolean evolved = c.getStage() != oldStage;
        result.setEvolved(evolved);
        result.setNewStageName(evolved ? c.getStageName() : "");
        result.setReaction(reaction);
        result.setTargetBonus(targetBonus);
        return result;
    }

    /** Returns a message for the user */
    public String nextDay(Student s) {
        int streak = s.getStreak();
        int newDay = s.getDay() + 1;
        String message;

        if (s.getTodayMinutes() > 0) {
            // Studied today: streak grows
            streak++;
            s.setStreak(streak);
            message = "Day " + newDay + " begins. Streak: " + streak
                    + (streak == 1 ? " day!" : " days!");
        } else if (s.hasStreakShield()) {
            // Missed a day, but the shield protects the streak (and is used up)
            s.setStreakShield(false);
            message = "You missed a day, but your Streak Charm protected your "
                    + streak + "-day streak.";
        } else {
            s.setStreak(0);
            message = "You missed a day. Your streak was reset.";
        }

        s.setDay(newDay);
        s.setTodayMinutes(0);
        s.setTargetBonusGiven(false);   // a new day, a new target bonus
        int examIn = s.getExamInDays();
        if (examIn == 0) {
            message = message + " Exam day today. You've got this!";
        } else if (examIn > 0) {
            message = message + " Exam in " + examIn + (examIn == 1 ? " day." : " days.");
        }
        return message;
    }

    /** slot starts from 0 */
    public StudyResult useItem(Student s, int slot) throws InvalidInputException {
        Companion c = s.getCompanion();
        if (c == null) {
            throw new InvalidInputException("You need a companion to use items.");
        }
        ShopItem[] items = s.getInventory().getItems();
        if (slot < 0 || slot >= items.length) {
            throw new InvalidInputException("That inventory slot does not exist.");
        }

        int oldLevel = c.getLevel();
        int oldStage = c.getStage();
        int oldXp = c.getTotalXp();

        // use() FIRST, remove AFTER: if use() throws (e.g. a Toy buff is already active),
        // the item stays in the inventory.
        String msg = items[slot].use(s);
        s.getInventory().remove(slot);

        int newLevel = c.getLevel();
        int levelsGained = Math.max(0, newLevel - oldLevel);
        int bonusCoins = levelsGained * LEVEL_UP_COINS;

        StudyResult result = new StudyResult();
        result.setAiAvailable(true);   // no AI call here unless a story is generated
        if (levelsGained > 0) {
            s.addCoins(bonusCoins);
            StoryChapter[] chapters = storyManager.generateChapters(s, oldLevel + 1, newLevel,
                    recentSubjects(s.getUsername(), ""));
            for (int i = 0; i < chapters.length; i++) {
                if (!chapters[i].isFromAI()) {
                    result.setAiAvailable(false);
                }
            }
            result.setNewChapters(chapters);
            msg = msg + " Level up! +" + bonusCoins + " coins";
        }

        result.setMessage(msg);
        result.setXpEarned(Math.max(0, c.getTotalXp() - oldXp));
        result.setCoinsEarned(bonusCoins);
        result.setLeveledUp(levelsGained > 0);
        result.setNewLevel(newLevel);
        boolean evolved = c.getStage() != oldStage;
        result.setEvolved(evolved);
        result.setNewStageName(evolved ? c.getStageName() : "");
        result.setReaction("");
        return result;
    }

    /** New array with exactly the number of logs */
    public StudyLog[] getAllLogs() {
        StudyLog[] copy = new StudyLog[logCount];
        for (int i = 0; i < logCount; i++) {
            copy[i] = logs[i];
        }
        return copy;
    }

    public void loadLogs() {
        logs = new StudyLog[MAX_LOGS];
        logCount = 0;
        // A missing file means no logs
        String[] lines = FileManager.readLines(LOGS_FILE);
        if (lines == null) {
            return;
        }
        for (int i = 0; i < lines.length && logCount < MAX_LOGS; i++) {
            if (lines[i] == null || lines[i].trim().isEmpty()) {
                continue;
            }
            String[] p = lines[i].split("\\|", -1);
            if (p.length != 7) {
                continue;   // broken line: skip, never crash
            }
            try {
                logs[logCount] = new StudyLog(p[0], Integer.parseInt(p[1].trim()), p[2],
                        Integer.parseInt(p[3].trim()), p[4],
                        Integer.parseInt(p[5].trim()), Integer.parseInt(p[6].trim()));
                logCount++;
            } catch (NumberFormatException e) {
                // broken line: skip
            }
        }
    }

    public void saveLogs() {
        String[] lines = new String[logCount];
        for (int i = 0; i < logCount; i++) {
            lines[i] = logs[i].toFileLine();
        }
        FileManager.writeLines(LOGS_FILE, lines, logCount);
    }

    // ------------------------------------------------------------------
    // Private helpers used by the methods above
    // ------------------------------------------------------------------

    private boolean isValidMood(String mood) {
        return mood.equals("HAPPY") || mood.equals("NORMAL") || mood.equals("TIRED");
    }

    /** Up to 3 most recent distinct subjects of this student, newest first (for the story prompt). */
    private String recentSubjects(String username, String current) {
        String[] found = new String[3];
        int count = 0;
        if (current != null && !current.isEmpty()) {
            found[count] = current;
            count++;
        }
        for (int i = logCount - 1; i >= 0 && count < 3; i--) {
            if (!logs[i].getUsername().equals(username)) {
                continue;
            }
            boolean seen = false;
            for (int j = 0; j < count; j++) {
                if (found[j].equalsIgnoreCase(logs[i].getSubject())) {
                    seen = true;
                }
            }
            if (!seen) {
                found[count] = logs[i].getSubject();
                count++;
            }
        }
        String text = "";
        for (int i = 0; i < count; i++) {
            text = text + (i > 0 ? ", " : "") + found[i];
        }
        return text;
    }

    // XP formula pieces (values from FRAMEWORK.md section 3)
    /** Base XP = minutes / 5 with integer division (47 minutes -> 9, not 9.4). */
    private int baseXp(int minutes) {
        return minutes / 5;
    }

    private double moodMultiplier(String mood) {
        if (mood.equals("HAPPY")) {
            return 1.2;
        }
        if (mood.equals("TIRED")) {
            return 0.8;
        }
        return 1.0;
    }

    private double streakMultiplier(int streak) {
        if (streak >= 7) {
            return 1.2;
        }
        if (streak >= 3) {
            return 1.1;
        }
        return 1.0;
    }

    private double xpBoostMultiplier() {
        return 1.5;
    }
}