package model;

/**
 * STUB - a dragon companion (loves challenges; gets a bonus for long study sessions).
 * Owner: Jianbao
 */
public class Dragon extends Companion {
    
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "Yes! That's the fire I like to see! Again tomorrow!",
        "Hah! Another challenge crushed. Bring on the next one!",
        "My flames burn brighter every time you study!",
        "Is that all? I know you can go even longer!",
        "Together we'll climb to the top of the mountain!",
        "Victory is ours, partner! Rest, then roar again!"
    };
    public Dragon(String name, int totalXp) {
        super(name, totalXp);
    }

    public String getSpecies() {
        return "DRAGON";
    }
    /** Dragon: 60 minutes or more gives x1.2, otherwise x1.0. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        if (minutes >= 60) {
            return 1.2;
        }
        return 1.0;
    }
    
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Dragon Egg";
        } else if (stage == 1) {
            return "Baby Dragon";
        }
        return "Great Dragon";
    }

    public String getPersonality() {
        return "hot-blooded, energetic and loves challenges; speaks boldly with lots of excitement";
    }

    public String getFallbackLine() {
        return LINES[RANDOM.nextInt(LINES.length)];
    }
}
