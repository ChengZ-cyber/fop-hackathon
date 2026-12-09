package model;

import java.util.Random;

/** A cheerful forest frog in a mushroom cap who loves rainy days. XP bonus for 45-89 minute sessions. */
public class Frog extends Companion {
    // Random picks one of the preset lines below (nextInt(n) gives 0 to n-1).
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "Ribbit! That was a great session!",
        "Like rain on the moss, a little every day.",
        "Hop, hop, learn, learn!",
        "The forest is proud of you today.",
        "Great focus! My cap is spinning with joy.",
        "You made today a sunny-rainy day."
    };

    private static final String[] REST_LINES = {
        "Ribbit! Time to rest on a lily pad.",
        "Even frogs sit still between hops. Take a break!",
        "Let's listen to the rain for a bit.",
        "Stretch your legs. Big hops come after rest!"
    };

    public Frog(String name, int totalXp) {
        super(name, totalXp);
    }

    /** Always "FROG". */
    public String getSpecies() {
        return "FROG";
    }

    /** Frog: a 45-89 minute session gives x1.2, otherwise x1.0. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        if (minutes >= 45 && minutes <= 89) {
            return 1.2;
        }
        return 1.0;
    }

    /** Froglet (stage 0), Toadstool (stage 1), Forest Sage (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Froglet";
        } else if (stage == 1) {
            return "Toadstool";
        }
        return "Forest Sage";
    }

    /** Personality sent to the AI so the companion keeps its own voice. */
    public String getPersonality() {
        return "cheerful and curious forest frog; loves rain and mushrooms, says 'ribbit' when excited";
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
