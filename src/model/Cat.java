package model;
import java.util.Random;
/** A lazy, proud cat. Gets an XP bonus when the student is HAPPY. */
public class Cat extends Companion {
    // Random is a Java class that produces random numbers.
    // We use it to pick a random fallback line.
    private static final Random RANDOM = new Random();
    
    private static final String[] LINES = {
        "Hmph. You studied. I suppose that's... acceptable.",
        "Don't think I was waiting for you. I just happened to be awake.",
        "Good work. Now wake me when there's tuna.",
        "Fine, I'm a little proud of you. Just a little.",
        "Study again tomorrow. I'll supervise from this cushion.",
        "Not bad, human. Even a cat king started as a kitten."
    };

    private static final String[] REST_LINES = {
        "Even a Cat King naps. Go stretch, human.",
        "You have studied enough. Rest, or I will sit on your keyboard.",
        "Hmph. Take a break. I am not worried, I just want the lap.",
        "Close the books. A tired human is a boring human."
    };

    public Cat(String name, int totalXp) {
        super(name, totalXp);
    }
    /** Always "CAT". */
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
    /** Kitten (stage 0), Cat (stage 1), Cat King (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Kitten";
        } else if (stage == 1) {
            return "Cat";
        }
        return "Cat King";
    }
    /** Personality sent to the AI so the cat sounds lazy and proud. */
    public String getPersonality() {
        return "lazy, proud, secretly caring; speaks with a cool, slightly teasing tone";
    }
    /** Picks one line at random. nextInt(n) gives a number from 0 to n-1. */
    public String getFallbackLine() {
        return LINES[RANDOM.nextInt(LINES.length)];
    }
    /** Picks one rest line at random, in the cat's lazy and proud voice. */
    public String getRestLine() {
        return REST_LINES[RANDOM.nextInt(REST_LINES.length)];
    }
}
