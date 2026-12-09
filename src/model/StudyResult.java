package model;

/**
 * what logStudy / useItem return (XP, coins, level up, reaction, new chapters).
 * Owner: Jiahao
 */
public class StudyResult {

    private String message;
    private int xpEarned;
    private int coinsEarned;
    private boolean leveledUp;
    private int newLevel;
    private boolean evolved;
    private String newStageName;
    private String reaction;
    private boolean aiAvailable;
    private StoryChapter[] newChapters;
    private int targetBonus;          // coins for reaching the daily target with this log (0 = none)

    // XP breakdown: the value of each part of the XP formula (FRAMEWORK.md section 3).
    // Filled by GameEngine.logStudy(); useItem() leaves them all 0.
    private int baseXp;
    private double moodMultiplier;
    private double speciesMultiplier;
    private double streakMultiplier;
    private double buffMultiplier;

    /** Empty result: numbers 0, booleans false, Strings "", newChapters an empty array */
    public StudyResult() {
        this.message = "";
        this.newStageName = "";
        this.reaction = "";
        this.newChapters = new StoryChapter[0];
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getXpEarned() { return xpEarned; }
    public void setXpEarned(int xpEarned) { this.xpEarned = xpEarned; }

    /** Study coins + level-up bonus (FRAMEWORK.md section 3) */
    public int getCoinsEarned() { return coinsEarned; }
    public void setCoinsEarned(int coinsEarned) { this.coinsEarned = coinsEarned; }

    public boolean isLeveledUp() { return leveledUp; }
    public void setLeveledUp(boolean leveledUp) { this.leveledUp = leveledUp; }

    public int getNewLevel() { return newLevel; }
    public void setNewLevel(int newLevel) { this.newLevel = newLevel; }

    public boolean isEvolved() { return evolved; }
    public void setEvolved(boolean evolved) { this.evolved = evolved; }

    public String getNewStageName() { return newStageName; }
    public void setNewStageName(String newStageName) { this.newStageName = newStageName; }

    public String getReaction() { return reaction; }
    public void setReaction(String reaction) { this.reaction = reaction; }

    public boolean isAiAvailable() { return aiAvailable; }
    public void setAiAvailable(boolean aiAvailable) { this.aiAvailable = aiAvailable; }

    /** Coins paid for reaching the daily target with this log; already included in coinsEarned. */
    public int getTargetBonus() { return targetBonus; }
    public void setTargetBonus(int coins) { this.targetBonus = coins; }

    public StoryChapter[] getNewChapters() { return newChapters; }
    public void setNewChapters(StoryChapter[] newChapters) { this.newChapters = newChapters; }

    /** Base XP = minutes / 5 (integer division). 0 when not from logStudy. */
    public int getBaseXp() { return baseXp; }
    public void setBaseXp(int b) { this.baseXp = b; }

    /** Mood multiplier: 1.2 HAPPY, 1.0 NORMAL, 0.8 TIRED. */
    public double getMoodMultiplier() { return moodMultiplier; }
    public void setMoodMultiplier(double m) { this.moodMultiplier = m; }

    /** Species multiplier from companion.getSpeciesMultiplier(...) (each companion has its own). */
    public double getSpeciesMultiplier() { return speciesMultiplier; }
    public void setSpeciesMultiplier(double m) { this.speciesMultiplier = m; }

    /** Streak multiplier: 1.2 (7+ days), 1.1 (3+ days), otherwise 1.0. */
    public double getStreakMultiplier() { return streakMultiplier; }
    public void setStreakMultiplier(double m) { this.streakMultiplier = m; }

    /** Buff multiplier: 1.5 if XP_BOOST was active, otherwise 1.0. */
    public double getBuffMultiplier() { return buffMultiplier; }
    public void setBuffMultiplier(double m) { this.buffMultiplier = m; }
}
