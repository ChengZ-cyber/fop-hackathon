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
    }

    /** Polymorphism: same method as Admin, different answer. */
    public String getRole() {
        return "STUDENT";
    }

    /**
     * One line for users.txt:
     * STUDENT|username|password|coins|day|todayMinutes|streak|xpBoost|coinBoost|shield
     * int and boolean values are appended directly (Java turns them into text).
     */
    public String toFileLine() {
        String saveFileLines = "STUDENT|" + getUsername() + "|" + getPassword()
                            + "|" + getCoins() + "|" + getDay() + "|"
                            + getTodayMinutes() + "|" + getStreak() + "|"
                            + xpBoost + "|" + coinBoost + "|" + streakShield;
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
}
