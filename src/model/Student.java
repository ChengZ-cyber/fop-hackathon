package model;

/**
 * STUB - a student account with game progress, a companion and an inventory.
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

    /** New student: coins 0, day 1, everything else 0 / false */
    public Student(String username, String password) {
        super(username, password);
        this.coins = 0;
        this.day = 1;
        this.inventory = new Inventory();
        // TODO(Yunxian): check the starting values match FRAMEWORK.md section 6.2
    }

    public String getRole() {
        return "STUDENT";
    }

    public String toFileLine() {
        // TODO(Yunxian): STUDENT|username|password|coins|day|todayMinutes|streak|xpBoost|coinBoost|shield
        return "";
    }

    public Companion getCompanion() { return companion; }
    public void setCompanion(Companion c) { this.companion = c; }

    public Inventory getInventory() { return inventory; }

    public int getCoins() { return coins; }
    public void addCoins(int amount) {
        // TODO(Yunxian): add amount to coins
    }
    public void spendCoins(int amount) {
        // TODO(Yunxian): subtract amount from coins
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
