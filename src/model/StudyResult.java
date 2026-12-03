package model;

/**
 * STUB - what logStudy / useItem return (XP, coins, level up, reaction, new chapters).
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

    /** Empty result: numbers 0, booleans false, Strings "", newChapters an empty array */
    public StudyResult() {
        this.message = "";
        this.newStageName = "";
        this.reaction = "";
        this.newChapters = new StoryChapter[0];
        // TODO(Jiahao): check the default values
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

    public StoryChapter[] getNewChapters() { return newChapters; }
    public void setNewChapters(StoryChapter[] newChapters) { this.newChapters = newChapters; }
}
