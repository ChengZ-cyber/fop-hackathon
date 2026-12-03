package model;

/**
 * STUB - one chapter of a companion's story.
 * Owner: Jiahao
 */
public class StoryChapter {

    private String username;
    private int chapterNo;
    private int level;
    private String text;
    private boolean fromAI;   // false = offline (fallback) chapter

    public StoryChapter(String username, int chapterNo, int level, String text, boolean fromAI) {
        this.username = username;
        this.chapterNo = chapterNo;
        this.level = level;
        this.text = text;
        this.fromAI = fromAI;
    }

    public String getUsername() { return username; }
    public int getChapterNo() { return chapterNo; }
    public int getLevel() { return level; }
    public String getText() { return text; }
    public boolean isFromAI() { return fromAI; }
    // TODO(Jiahao): check these getters, add anything else you need
}
