package model;

import java.util.Random;

/** A round, squishy seal pup in a beanie who is easily delighted. XP bonus for short sessions up to 20 minutes. */
public class Seal extends Companion {
    // Random picks one of the preset lines below (nextInt(n) gives 0 to n-1).
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "Yay! *flap flap* You did it!",
        "Small wins are my favourite wins!",
        "Squish! That was so good!",
        "You studied! I'm doing a happy wiggle.",
        "Every little bit makes me bounce!",
        "Mochi approves! Very approves!"
    };

    private static final String[] REST_LINES = {
        "Flop time! Let's rest on the ice for a bit.",
        "*yawn* Even mochi needs a nap.",
        "Break time! I'll keep your seat warm.",
        "Let's stretch our flippers and rest."
    };

    public Seal(String name, int totalXp) {
        super(name, totalXp);
    }

    /** Always "SEAL". */
    public String getSpecies() {
        return "SEAL";
    }

    /** Seal: a short session of 20 minutes or less gives x1.2, otherwise x1.0. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        if (minutes <= 20) {
            return 1.2;
        }
        return 1.0;
    }

    /** Mochi Pup (stage 0), Mochi Seal (stage 1), Moon Mochi (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Mochi Pup";
        } else if (stage == 1) {
            return "Mochi Seal";
        }
        return "Moon Mochi";
    }

    /** Personality sent to the AI so the companion keeps its own voice. */
    public String getPersonality() {
        return "round, squishy and easily delighted; claps its flippers and speaks with happy energy";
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
