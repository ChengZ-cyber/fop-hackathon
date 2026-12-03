package model;

/**
 * STUB - base class for a study companion (Cat or Dragon).
 * Owner: Jianbao
 */
public abstract class Companion {

    private String name;
    private int totalXp;

    public Companion(String name, int totalXp) {
        this.name = name;
        this.totalXp = totalXp;
    }

    public String getName() {
        return name;
    }

    public int getTotalXp() {
        return totalXp;
    }

    public int getLevel() {
        // TODO(Jianbao): totalXp / 100 + 1
        return 3;
    }

    public int getStage() {
        // TODO(Jianbao): Lv1-4 -> 0, Lv5-9 -> 1, Lv10+ -> 2
        return 0;
    }

    public int getXpIntoLevel() {
        // TODO(Jianbao): totalXp % 100
        return 50;
    }

    public int getXpToNextLevel() {
        // TODO(Jianbao): 100 - totalXp % 100
        return 50;
    }

    public void addXp(int amount) {
        // TODO(Jianbao): add amount to totalXp
    }

    /** "CAT" or "DRAGON" */
    public abstract String getSpecies();

    public abstract double getSpeciesMultiplier(int minutes, String mood);

    public abstract String getStageName();

    /** Personality description used in AI prompts */
    public abstract String getPersonality();

    /** Preset line used when the AI is unavailable */
    public abstract String getFallbackLine();
}
