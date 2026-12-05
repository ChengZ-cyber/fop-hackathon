package model;

/**
 * STUB - a cat companion (lazy and proud; gets a bonus when the student is HAPPY).
 * Owner: Jianbao
 */
public class Cat extends Companion {
    private static final Random RANDOM = new Random();   // Random picks a fallback line
    
    private static final String[] LINES = {
        "Hmph. You studied. I suppose that's... acceptable.",
        "Don't think I was waiting for you. I just happened to be awake.",
        "Good work. Now wake me when there's tuna.",
        "Fine, I'm a little proud of you. Just a little.",
        "Study again tomorrow. I'll supervise from this cushion.",
        "Not bad, human. Even a cat king started as a kitten."
    };

    public Cat(String name, int totalXp) {
        super(name, totalXp);
    }

    public String getSpecies() {
        return "CAT";
    }
    /** Cat: happy mood gives x1.2, otherwise x1.0. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        if (mood.equals("HAPPY")) {
            return 1.2;
        }
        return 1.0;
    }

    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Kitten";
        } else if (stage == 1) {
            return "Cat";
        }
        return "Cat King";
    }

    public String getPersonality() {
        return "lazy, proud, secretly caring; speaks with a cool, slightly teasing tone";
    }

    public String getFallbackLine() {
        return LINES[RANDOM.nextInt(LINES.length)];
    }
}
