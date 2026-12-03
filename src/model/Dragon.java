package model;

/**
 * STUB - a dragon companion (loves challenges; gets a bonus for long study sessions).
 * Owner: Jianbao
 */
public class Dragon extends Companion {

    public Dragon(String name, int totalXp) {
        super(name, totalXp);
    }

    public String getSpecies() {
        return "DRAGON";
    }

    public double getSpeciesMultiplier(int minutes, String mood) {
        // TODO(Jianbao): minutes >= 60 -> 1.2, otherwise 1.0
        return 1.0;
    }

    public String getStageName() {
        // TODO(Jianbao): stage 0 Dragon Egg / 1 Baby Dragon / 2 Great Dragon
        return "Dragon Egg";
    }

    public String getPersonality() {
        // TODO(Jianbao): personality text for AI prompts
        return "(stub) a fiery dragon who loves challenges";
    }

    public String getFallbackLine() {
        // TODO(Jianbao): preset lines (can pick one at random)
        return "(stub) Roar! More study!";
    }
}
