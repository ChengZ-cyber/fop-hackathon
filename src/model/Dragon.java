package model;

import java.util.Random;

/** A hot-blooded dragon that loves challenges. Gets an XP bonus for long study sessions. */
public class Dragon extends Companion {
    // Random is a Java class that produces random numbers.
    // We use it to pick a random fallback line.
    private static final Random RANDOM = new Random();

    private static final String[] LINES = {
        "Yes! That's the fire I like to see! Again tomorrow!",
        "Hah! Another challenge crushed. Bring on the next one!",
        "My flames burn brighter every time you study!",
        "Is that all? I know you can go even longer!",
        "Together we'll climb to the top of the mountain!",
        "Victory is ours, partner! Rest, then roar again!"
    };

    private static final String[] REST_LINES = {
        "Even dragons land to rest their wings! Take five, partner!",
        "A fierce day of study! Now rest, so tomorrow we roar louder!",
        "Even fire needs fuel. Eat, drink, and recover!",
        "You crushed it today! Recharge, and the next challenge is ours!"
    };

    public Dragon(String name, int totalXp) {
        super(name, totalXp);
    }
    /** Always "DRAGON". */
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
    /** Dragon Egg (stage 0), Baby Dragon (stage 1), Great Dragon (stage 2). */
    public String getStageName() {
        int stage = getStage();
        if (stage == 0) {
            return "Dragon Egg";
        } else if (stage == 1) {
            return "Baby Dragon";
        }
        return "Great Dragon";
    }
    /** Personality sent to the AI so the dragon sounds bold and energetic. */
    public String getPersonality() {
        return "hot-blooded, energetic and loves challenges; speaks boldly with lots of excitement";
    }
    /** Picks one line at random. nextInt(n) gives a number from 0 to n-1. */
    public String getFallbackLine() {
        return LINES[RANDOM.nextInt(LINES.length)];
    }
    /** Picks one rest line at random, in the dragon's bold voice. */
    public String getRestLine() {
        return REST_LINES[RANDOM.nextInt(REST_LINES.length)];
    }
}
