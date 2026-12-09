package model;

import java.util.Random;

/** A shy but loyal highland calf hiding behind its fringe. A small XP bonus on every session. */
public class HighlandCow extends Companion {
    // Random picks one of the preset lines below (nextInt(n) gives 0 to n-1).
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "I... I saw you study. Well done.",
        "Every bit counts. I'm counting with you.",
        "Slow and steady. We got there again.",
        "Thank you for coming back today.",
        "My fringe hides it, but I'm smiling.",
        "You're doing great. Truly."
    };

    private static final String[] REST_LINES = {
        "Um... maybe rest a little? I'll wait right here.",
        "Even the hills take a break from the wind. Rest now.",
        "You worked a lot. Please drink some water.",
        "Let's sit in the grass for a while."
    };

    public HighlandCow(String name, int totalXp) {
        super(name, totalXp);
    }

    /** Always "HIGHLAND". */
    public String getSpecies() {
        return "HIGHLAND";
    }

    /** Highland cow: slow and steady, every session gives x1.1. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        return 1.1;
    }

    /** Calf (stage 0), Highland Cow (stage 1), Highland Chief (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Calf";
        } else if (stage == 1) {
            return "Highland Cow";
        }
        return "Highland Chief";
    }

    /** Personality sent to the AI so the companion keeps its own voice. */
    public String getPersonality() {
        return "shy, gentle and very loyal; speaks quietly with warm, simple words";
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
