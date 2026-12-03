package model;

/**
 * STUB - a cat companion (lazy and proud; gets a bonus when the student is HAPPY).
 * Owner: Jianbao
 */
public class Cat extends Companion {

    public Cat(String name, int totalXp) {
        super(name, totalXp);
    }

    public String getSpecies() {
        return "CAT";
    }

    public double getSpeciesMultiplier(int minutes, String mood) {
        // TODO(Jianbao): mood == HAPPY -> 1.2, otherwise 1.0
        return 1.0;
    }

    public String getStageName() {
        // TODO(Jianbao): stage 0 Kitten / 1 Cat / 2 Cat King
        return "Kitten";
    }

    public String getPersonality() {
        // TODO(Jianbao): personality text for AI prompts
        return "(stub) a lazy, proud cat";
    }

    public String getFallbackLine() {
        // TODO(Jianbao): preset lines (can pick one at random)
        return "(stub) Meow. Not bad.";
    }
}
