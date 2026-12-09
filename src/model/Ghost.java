package model;

import java.util.Random;

/** A gentle little ghost with a lantern who helps at night. XP bonus when the student feels TIRED. */
public class Ghost extends Companion {
    // Random picks one of the preset lines below (nextInt(n) gives 0 to n-1).
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "Boo! ...I mean, good job.",
        "Even tired, you kept the lantern lit.",
        "Quiet work is still great work.",
        "I'll float here and keep you company.",
        "That was brave. I'm glowing a little.",
        "The night is calmer when you study."
    };

    private static final String[] REST_LINES = {
        "Let the lantern rest, and you too.",
        "Boo... it's time for a break. A gentle one.",
        "Close your eyes for a moment. I'll keep watch.",
        "Even ghosts float down to rest sometimes."
    };

    public Ghost(String name, int totalXp) {
        super(name, totalXp);
    }

    /** Always "GHOST". */
    public String getSpecies() {
        return "GHOST";
    }

    /** Ghost: studying while TIRED gives x1.2, otherwise x1.0. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        if (mood.equals("TIRED")) {
            return 1.2;
        }
        return 1.0;
    }

    /** Wisp (stage 0), Boo (stage 1), Lantern Spirit (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Wisp";
        } else if (stage == 1) {
            return "Boo";
        }
        return "Lantern Spirit";
    }

    /** Personality sent to the AI so the companion keeps its own voice. */
    public String getPersonality() {
        return "gentle, soft-spoken little ghost; a bit shy, likes quiet nights and warm light";
    }

    /** Picks one preset line at random (used when the AI is not available). */
    public String getFallbackLine() {
        return LINES[RANDOM.nextInt(LINES.length)];
    }

    /** Picks one rest reminder at random, in this companion's voice. */
    public String getRestLine() {
        return REST_LINES[RANDOM.nextInt(REST_LINES.length)];
    }
}
