package model;

/** One saved study record. Immutable: only constructor + getters. */
public class StudyLog {
    private String username;
    private int day;
    private String subject;
    private int minutes;
    private String mood;
    private int xp;
    private int coins;

    public StudyLog(String username, int day, String subject, int minutes, String mood, int xp, int coins) {
        this.username = username;
        this.day = day;
        this.subject = subject;
        this.minutes = minutes;
        this.mood = mood;
        this.xp = xp;
        this.coins = coins;
    }

    public String getUsername() { return username; }
    public int getDay() { return day; }
    public String getSubject() { return subject; }
    public int getMinutes() { return minutes; }
    public String getMood() { return mood; }
    public int getXp() { return xp; }
    public int getCoins() { return coins; }

    /** Format: username|day|subject|minutes|mood|xp|coins */
    public String toFileLine() {
        return username + "|" + day + "|" + subject + "|" + minutes + "|" + mood + "|" + xp + "|" + coins;
    }
}
