package model;

/**
 * Base class for a student's companion (Capybara, HighlandCow, Frog, Ghost or Seal).
 * Level, stage and XP progress are all calculated from totalXp.
 */
public abstract class Companion {

    private String name;
    private int totalXp;

    public Companion(String name, int totalXp) {
        this.name = name;
        this.totalXp = totalXp;
    }
    /** The companion's name chosen by the student. */
    /** New name; the rules are checked in UserManager.renameCompanion first. */
    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
    /** All XP the companion has earned so far. */
    public int getTotalXp() {
        return totalXp;
    }
    /** Every 100 XP is one level; level starts at 1. */
    public int getLevel() {
        return totalXp / 100 + 1; 
    }
    /** Evolution stage: Lv1-4 -> 0, Lv5-9 -> 1, Lv10+ -> 2. */
    public int getStage() {
        int level = getLevel();
        if (level >= 10) {
            return 2;
        } else if (level >= 5) {
            return 1;
        }
        return 0;
    }
    /** XP already collected inside the current level (0-99). */
    public int getXpIntoLevel() {
        return totalXp % 100;
    }
    /** XP still needed to reach the next level. */
    public int getXpToNextLevel() {
        return 100 - totalXp % 100;
    }
    /** Only adds XP. GameEngine compares level/stage before and after to detect level-ups. */
    public void addXp(int amount) {
        totalXp += amount;
    }

    /** "CAPYBARA", "HIGHLAND", "FROG", "GHOST" or "SEAL" */
    public abstract String getSpecies();
    /** Species bonus used in the XP formula (each subclass looks at mood and/or minutes). */
    public abstract double getSpeciesMultiplier(int minutes, String mood);
    /** Name of the current evolution stage, different for each species. */
    public abstract String getStageName();

    /** Personality description used in AI prompts */
    public abstract String getPersonality();

    /** Preset line used when the AI is unavailable */
    public abstract String getFallbackLine();
    
    /** A line the companion says when the student has studied a lot today and should rest. */
    public abstract String getRestLine();
}
