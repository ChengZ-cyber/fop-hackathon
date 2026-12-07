package model;

/** Result of logging a study session or using an item. Filled with setters by GameEngine. */
public class StudyResult {
    private int xpEarned = 0;
    private int coinsEarned = 0;
    private boolean leveledUp = false;
    private int newLevel = 0;
    private boolean evolved = false;
    private String newStageName = "";
    private String reaction = "";
    private String message = "";
    private boolean aiAvailable = true;
    private StoryChapter[] newChapters = new StoryChapter[0];

    public StudyResult() { }

    public int getXpEarned() { return xpEarned; }
    public void setXpEarned(int v) { xpEarned = v; }
    public int getCoinsEarned() { return coinsEarned; }
    public void setCoinsEarned(int v) { coinsEarned = v; }
    public boolean isLeveledUp() { return leveledUp; }
    public void setLeveledUp(boolean v) { leveledUp = v; }
    public int getNewLevel() { return newLevel; }
    public void setNewLevel(int v) { newLevel = v; }
    public boolean isEvolved() { return evolved; }
    public void setEvolved(boolean v) { evolved = v; }
    public String getNewStageName() { return newStageName; }
    public void setNewStageName(String v) { newStageName = v; }
    public String getReaction() { return reaction; }
    public void setReaction(String v) { reaction = v; }
    public String getMessage() { return message; }
    public void setMessage(String v) { message = v; }
    public boolean isAiAvailable() { return aiAvailable; }
    public void setAiAvailable(boolean v) { aiAvailable = v; }
    public StoryChapter[] getNewChapters() { return newChapters; }
    public void setNewChapters(StoryChapter[] v) { newChapters = v; }
}
