package service;

import exception.AIServiceException;
import model.Companion;
import model.Student;
import model.StoryChapter;

/**
 * Generates, stores and loads story chapters.
 * Uses plain arrays + an int counter only (no java.util collections or Arrays class).
 * When an array is full or must be trimmed, we copy it with a simple for loop.
 */
public class StoryManager {
    public static final int MAX_CHAPTERS_PER_STUDENT = 50;
    private static final String FILE = "data/stories.txt";

    private StoryChapter[] chapters = new StoryChapter[200];
    private int chapterCount = 0;
    private AIHelper ai;

    public StoryManager(AIHelper ai) {
        this.ai = ai;
    }


    /** Returns a new array of length len holding the first elements of src (grow or trim). */
    private static StoryChapter[] copyChapters(StoryChapter[] src, int len) {
        StoryChapter[] out = new StoryChapter[len];
        for (int i = 0; i < len && i < src.length; i++) {
            out[i] = src[i];
        }
        return out;
    }

    /** Number of chapters this student already has. */
    private int countFor(String username) {
        int n = 0;
        for (int i = 0; i < chapterCount; i++) {
            if (chapters[i].getUsername().equals(username)) n++;
        }
        return n;
    }

    /** Text of the student's latest chapter, or "" if none (shortened for the prompt). */
    private String lastSummary(String username) {
        StoryChapter last = null;
        for (int i = 0; i < chapterCount; i++) {
            if (chapters[i].getUsername().equals(username)) last = chapters[i];
        }
        if (last == null) return "";
        String t = last.getText();
        if (t.length() > 150) {
            return t.substring(0, 150);
        }
        return t;
    }

    /** One new chapter for every level from fromLevel to toLevel. Returns only the new chapters. */
    public StoryChapter[] generateChapters(Student s, int fromLevel, int toLevel, String recentSubjects) {
        StoryChapter[] made = new StoryChapter[Math.max(0, toLevel - fromLevel + 1)];
        int madeCount = 0;
        Companion c = s.getCompanion();
        for (int lv = fromLevel; lv <= toLevel; lv++) {
            int existing = countFor(s.getUsername());
            if (existing >= MAX_CHAPTERS_PER_STUDENT) break;
            int no = existing + 1;

            String prompt = "Write the next chapter of a short story about a study companion named "
                    + c.getName() + ". Personality: " + c.getPersonality()
                    + ". The companion has just reached level " + lv + ". "
                    + "Previous chapter: " + lastSummary(s.getUsername()) + ". "
                    + "The student recently studied: " + recentSubjects + ". "
                    + "Relate the story to those subjects. English only, maximum 120 words, story text only.";

            StoryChapter ch;
            try {
                String text = ai.ask("STORY", prompt).trim();
                if (text.isEmpty()) throw new AIServiceException("Empty story reply.");
                ch = new StoryChapter(s.getUsername(), no, lv, true, text);
            } catch (AIServiceException e) {
                ch = new StoryChapter(s.getUsername(), no, lv, false, fallbackStory(c, no));
            }
            if (chapterCount == chapters.length) {
                chapters = copyChapters(chapters, chapters.length * 2);
            }
            chapters[chapterCount++] = ch;
            made[madeCount++] = ch;
        }
        return copyChapters(made, madeCount);
    }

    /** All chapters of a student in chapter order, exact-length array. */
    public StoryChapter[] getChapters(String username) {
        StoryChapter[] out = new StoryChapter[countFor(username)];
        int n = 0;
        for (int i = 0; i < chapterCount; i++) {
            if (chapters[i].getUsername().equals(username)) out[n++] = chapters[i];
        }
        // simple insertion sort by chapterNo
        for (int i = 1; i < out.length; i++) {
            StoryChapter key = out[i];
            int j = i - 1;
            while (j >= 0 && out[j].getChapterNo() > key.getChapterNo()) {
                out[j + 1] = out[j];
                j--;
            }
            out[j + 1] = key;
        }
        return out;
    }

    /** Load data/stories.txt. Bad lines are skipped. */
    public void loadAll() {
        chapters = new StoryChapter[200];
        chapterCount = 0;
        String[] lines = FileManager.readLines(FILE);
        if (lines == null) return;
        for (int i = 0; i < lines.length; i++) {
            String[] p = lines[i].split("\\|", 5);
            if (p.length != 5) continue;
            try {
                int no = Integer.parseInt(p[1].trim());
                int lv = Integer.parseInt(p[2].trim());
                boolean fromAI = Boolean.parseBoolean(p[3].trim());
                if (chapterCount == chapters.length) {
                    chapters = copyChapters(chapters, chapters.length * 2);
                }
                chapters[chapterCount++] = new StoryChapter(p[0], no, lv, fromAI, FileManager.unescape(p[4]));
            } catch (NumberFormatException e) {
                // skip bad line
            }
        }
    }

    /** Save every chapter. Format: username|chapterNo|level|fromAI|text (text escaped). */
    public void saveAll() {
        String[] lines = new String[chapterCount];
        for (int i = 0; i < chapterCount; i++) {
            StoryChapter c = chapters[i];
            lines[i] = c.getUsername() + "|" + c.getChapterNo() + "|" + c.getLevel() + "|"
                    + c.isFromAI() + "|" + FileManager.escape(c.getText());
        }
        FileManager.writeLines(FILE, lines);
    }

    // ---------------- Fallback stories (original, 10 per species) ----------------

    private static final String[] CAT_STORIES = {
        "NAME curled up beside the desk lamp and watched the pages turn. Every new word made the little cat's ears twitch with curiosity.",
        "One night NAME heard a tiny rustle in the bookshelf. It was only a loose bookmark, but NAME decided to guard the books anyway.",
        "NAME learned to leap onto the highest shelf. From up there, the whole room looked like a map waiting to be explored.",
        "A storm rattled the windows, yet NAME stayed calm. Studying together made the thunder feel very far away.",
        "NAME found a shiny button under the sofa and kept it as a lucky charm. Since then, every hard question felt a little easier.",
        "The neighbourhood cats gathered to ask NAME for study tips. NAME's answer was simple: a little each day, and a nap in between.",
        "NAME climbed the old oak tree at dusk and watched the lanterns light up. Each light felt like a goal that had been reached.",
        "When the exams drew near, NAME stayed up late purring softly. The steady sound helped everyone in the house focus.",
        "NAME discovered a hidden path behind the garden wall. It led to a quiet courtyard perfect for reading under the moon.",
        "At last NAME stood on the rooftop as the sun rose. All the long evenings of learning had turned into quiet, glowing confidence."
    };

    private static final String[] DRAGON_STORIES = {
        "NAME hatched with a tiny puff of smoke and blinked at the stack of books. The first spark of curiosity warmed the whole room.",
        "NAME practised breathing a small flame, careful not to burn the notes. Patience, the little dragon learned, is also a kind of fire.",
        "High in the mountain cave, NAME gathered shiny coins and shinier ideas. The ideas, it turned out, were worth much more.",
        "A cold wind swept the valley, but NAME's scales glowed warm. Studying kept the little dragon's heart burning bright.",
        "NAME flew over the village and spotted a lost traveller. A map from the day's lesson helped guide the traveller home.",
        "The elder dragons challenged NAME to a riddle contest. Thanks to steady practice, NAME solved every riddle before sunrise.",
        "NAME's wings grew stronger with every page read. Soon the little dragon could soar above the clouds without tiring.",
        "In a hidden cavern, NAME found a wall of ancient symbols. Slowly, with careful thought, the dragon began to decode them.",
        "A great storm swallowed the sky, yet NAME flew straight through it. The lessons of past nights kept every wingbeat steady.",
        "Finally NAME perched on the tallest peak and roared with joy. The whole valley echoed with the sound of hard work paid off."
    };

    /** Choose a preset story by chapter number (loops after 10). */
    private String fallbackStory(Companion c, int chapterNo) {
        String[] set = CAT_STORIES;
        if (c.getSpecies().equalsIgnoreCase("DRAGON")) {
            set = DRAGON_STORIES;
        }
        return set[(chapterNo - 1) % set.length].replace("NAME", c.getName());
    }
}
