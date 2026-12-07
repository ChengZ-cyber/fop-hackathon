package model;

/** One story chapter. fromAI == false means it is a preset fallback chapter. */
public class StoryChapter {
    private String username;
    private int chapterNo;
    private int level;
    private boolean fromAI;
    private String text;

    public StoryChapter(String username, int chapterNo, int level, boolean fromAI, String text) {
        this.username = username;
        this.chapterNo = chapterNo;
        this.level = level;
        this.fromAI = fromAI;
        this.text = text;
    }

    public String getUsername() { return username; }
    public int getChapterNo() { return chapterNo; }
    public int getLevel() { return level; }
    public boolean isFromAI() { return fromAI; }
    public String getText() { return text; }
}
