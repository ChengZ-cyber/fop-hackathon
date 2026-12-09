package model;

import java.util.Random;

/** A calm, unbothered capybara with a yuzu on its head. XP bonus when the student feels NORMAL. */
public class Capybara extends Companion {
    // Random picks one of the preset lines below (nextInt(n) gives 0 to n-1).
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "Nice. Steady and calm, just how I like it.",
        "No rush. You did good today.",
        "A little study, a little soak. Perfect day.",
        "I believe in you. Also in snacks.",
        "You stayed calm and kept going. Respect.",
        "The yuzu and I are proud of you."
    };

    private static final String[] REST_LINES = {
        "Time to soak. Even hot springs need you to get out sometimes.",
        "Relax for a bit. The books will still be here.",
        "Deep breath. Stretch. Then maybe a snack.",
        "You did plenty. Let's float for a while."
    };

    public Capybara(String name, int totalXp) {
        super(name, totalXp);
    }

    /** Always "CAPYBARA". */
    public String getSpecies() {
        return "CAPYBARA";
    }

    /** Capybara: a calm, NORMAL mood gives x1.2, otherwise x1.0. */
    public double getSpeciesMultiplier(int minutes, String mood) {
        if (mood.equals("NORMAL")) {
            return 1.2;
        }
        return 1.0;
    }

    /** Capy Pup (stage 0), Capybara (stage 1), Hot Spring King (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Capy Pup";
        } else if (stage == 1) {
            return "Capybara";
        }
        return "Hot Spring King";
    }

    /** Personality sent to the AI so the companion keeps its own voice. */
    public String getPersonality() {
        return "calm, unbothered and cosy; speaks slowly and kindly, nothing ever worries it";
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
