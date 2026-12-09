package model;

/**
 * A student account with game progress, a companion and an inventory.
 * The companion and inventory are NOT part of toFileLine(): they live
 * in companions.txt and inventory.txt (FRAMEWORK.md section 8).
 * Owner: Yunxian
 */
public class Student extends User {

    private int coins;
    private int day;
    private int todayMinutes;
    private int streak;
    private boolean xpBoost;
    private boolean coinBoost;
    private boolean streakShield;
    private Companion companion;      // null until the student creates one
    private Inventory inventory;

    // Answers from the questions after choosing a companion (onboarding.html)
    private boolean onboarded;        // false until the questions are answered or skipped
    private int dailyTarget;          // minutes per day, 0 = no target
    private String studyLevel;        // one of STUDY_LEVELS, "" = not given
    private int examDay;              // the game day of the exam, 0 = no exam
    private boolean targetBonusGiven; // true once today's target bonus was paid
    private String theme;             // one of THEMES: the colours of every page for this student
    private String recoveryHash;      // the recovery code, hashed like a password ("" = none yet)

    /** The page themes a student can pick; the first one is the default. */
    public static final String[] THEMES = { "matcha", "midnight", "oak", "night", "sakura" };

    /** Coins paid the first time the daily target is reached each day (not doubled by COIN_BOOST). */
    public static final int TARGET_BONUS_COINS = 10;
    /** The allowed answers for "Where are you in your studies?" */
    public static final String[] STUDY_LEVELS = { "HIGH_SCHOOL", "UNDERGRAD", "MASTERS", "PHD", "WORKING", "OTHER" };
    /** The same levels in words, for AI prompts (same order as STUDY_LEVELS). */
    private static final String[] STUDY_LEVEL_WORDS = { "a high school student", "a university undergraduate",
            "a Master's student", "a PhD student", "a working professional", "a self-learner" };

    /** Minutes in one day after which the companion reminds the student to rest. */
    public static final int REST_MINUTES = 200;

    /** True when the student has studied REST_MINUTES or more today. */
    public boolean needsRest() {
        return todayMinutes >= REST_MINUTES;
    }

    /** New student: coins 0, day 1, everything else 0 / false (FRAMEWORK 6.2). */
    public Student(String username, String password) {
        super(username, password);
        this.coins = 0;
        this.day = 1;
        this.inventory = new Inventory();
        this.todayMinutes = 0;
        this.streak = 0;
        this.coinBoost = false;
        this.streakShield = false;
        this.xpBoost = false;
        this.onboarded = false;
        this.dailyTarget = 0;
        this.studyLevel = "";
        this.examDay = 0;
        this.targetBonusGiven = false;
        this.theme = THEMES[0];
        this.recoveryHash = "";
    }

    /** Polymorphism: same method as Admin, different answer. */
    public String getRole() {
        return "STUDENT";
    }

    /**
     * One line for users.txt:
     * STUDENT|username|password|coins|day|todayMinutes|streak|xpBoost|coinBoost|shield
     *        |onboarded|dailyTarget|studyLevel|examDay|targetBonusGiven|theme|recoveryHash
     * int and boolean values are appended directly (Java turns them into text).
     * studyLevel and theme are always from STUDY_LEVELS / THEMES and recoveryHash is hex,
     * so none of them can break the line.
     */
    public String toFileLine() {
        String saveFileLines = "STUDENT|" + getUsername() + "|" + getPassword()
                            + "|" + getCoins() + "|" + getDay() + "|"
                            + getTodayMinutes() + "|" + getStreak() + "|"
                            + xpBoost + "|" + coinBoost + "|" + streakShield + "|"
                            + onboarded + "|" + dailyTarget + "|" + studyLevel + "|"
                            + examDay + "|" + targetBonusGiven + "|" + theme + "|" + recoveryHash;
        return saveFileLines;
    }

    public Companion getCompanion() { return companion; }
    public void setCompanion(Companion c) { this.companion = c; }

    public Inventory getInventory() { return inventory; }

    public int getCoins() { return coins; }

    public void setCoins(int coins) { this.coins = coins; }

    /** Adds coins. Affordability is checked in ShopManager.buy() before calling this. */
    public void addCoins(int amount) {
        coins += amount;
    }

    /** Subtracts coins. Balance checks happen in ShopManager.buy(), not here. */
    public void spendCoins(int amount) {
        coins -= amount;
    }

    public int getDay() { return day; }
    public void setDay(int day) { this.day = day; }

    public int getTodayMinutes() { return todayMinutes; }
    public void setTodayMinutes(int m) { this.todayMinutes = m; }

    public int getStreak() { return streak; }
    public void setStreak(int s) { this.streak = s; }

    public boolean hasXpBoost() { return xpBoost; }
    public void setXpBoost(boolean b) { this.xpBoost = b; }

    public boolean hasCoinBoost() { return coinBoost; }
    public void setCoinBoost(boolean b) { this.coinBoost = b; }

    public boolean hasStreakShield() { return streakShield; }
    public void setStreakShield(boolean b) { this.streakShield = b; }

    public boolean isOnboarded() { return onboarded; }
    public void setOnboarded(boolean b) { this.onboarded = b; }

    public int getDailyTarget() { return dailyTarget; }
    public void setDailyTarget(int minutes) { this.dailyTarget = minutes; }

    public String getStudyLevel() { return studyLevel; }
    public void setStudyLevel(String level) { this.studyLevel = level; }

    public int getExamDay() { return examDay; }
    public void setExamDay(int day) { this.examDay = day; }

    /** The saved (hashed) recovery code, "" if the student has none. */
    public String getRecoveryHash() { return recoveryHash; }
    /** Restores the saved value when loading users.txt. */
    public void setRecoveryHash(String saved) { this.recoveryHash = saved; }

    /** Saves a new recovery code (hashed; the plain code is shown to the student only once). */
    public void setRecoveryCode(String plainCode) {
        recoveryHash = hash(plainCode, newSalt());
    }

    /** True if code is this student's recovery code. */
    public boolean checkRecoveryCode(String code) {
        return !recoveryHash.isEmpty() && matches(recoveryHash, code);
    }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public boolean isTargetBonusGiven() { return targetBonusGiven; }
    public void setTargetBonusGiven(boolean b) { this.targetBonusGiven = b; }

    /** True when the student has a daily target and has studied at least that much today. */
    public boolean reachedTarget() {
        return dailyTarget > 0 && todayMinutes >= dailyTarget;
    }

    /** Days until the exam (0 = today), or -1 when there is no exam or it is over. */
    public int getExamInDays() {
        if (examDay <= 0 || examDay < day) {
            return -1;
        }
        return examDay - day;
    }

    /**
     * One sentence about the student for AI prompts, e.g.
     * " The student is a Master's student with an exam in 5 days." ("" when nothing is known).
     */
    public String profileForAI() {
        String who = "";
        for (int i = 0; i < STUDY_LEVELS.length; i++) {
            if (STUDY_LEVELS[i].equals(studyLevel)) {
                who = STUDY_LEVEL_WORDS[i];
            }
        }
        int examIn = getExamInDays();
        String exam = "";
        if (examIn == 0) {
            exam = "has an exam today";
        } else if (examIn > 0) {
            exam = "has an exam in " + examIn + (examIn == 1 ? " day" : " days");
        }
        if (who.isEmpty() && exam.isEmpty()) {
            return "";
        }
        if (who.isEmpty()) {
            return " The student " + exam + ".";
        }
        return " The student is " + who + (exam.isEmpty() ? "" : " and " + exam) + ".";
    }
}
