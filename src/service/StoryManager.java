package service;

import ai.AIHelper;
import exception.AIServiceException;
import model.Companion;
import model.StoryChapter;
import model.Student;

/**
 * Story chapters: generate (AI + offline fallback), load/save stories.txt.
 * Owner: Jiahao
 */
public class StoryManager {

    private AIHelper ai;
    // Chapters: plain array + counter (no Collections). Capacity from FRAMEWORK.md section 12.
    private static final int MAX_PER_STUDENT = 50;
    private static final String STORIES_FILE = "data/stories.txt";
    private StoryChapter[] chapters = new StoryChapter[500];   // grows (manual copy) when full
    private int count = 0;

    public StoryManager(AIHelper ai) {
        this.ai = ai;
    }

    /** One chapter per level from fromLevel+1 to toLevel; catches AIServiceException inside -> fallback */
    public StoryChapter[] generateChapters(Student s, int fromLevel, int toLevel, String recentSubjects) {
        Companion c = s.getCompanion();
        String username = s.getUsername();

        int levels = Math.max(0, toLevel - fromLevel + 1);
        StoryChapter[] created = new StoryChapter[levels];
        int createdCount = 0;

        // One chapter for every level in fromLevel..toLevel (GameEngine passes oldLevel + 1 as fromLevel)
        for (int level = fromLevel; level <= toLevel; level++) {
            int existing = countFor(username);
            if (existing >= MAX_PER_STUDENT) {
                break;   // this student's story is full
            }
            int chapterNo = existing + 1;

            String text = null;
            boolean fromAI = true;
            try {
                String prompt = "Write chapter " + chapterNo + " of a short story about a "
                        + "study companion named " + c.getName() + ". Personality: "
                        + c.getPersonality() + ". The companion just reached level " + level
                        + ". Previous chapter summary: " + lastChapterSummary(username)
                        + ". The student recently studied: " + recentSubjects
                        + "." + s.profileForAI()
                        + ". Weave in the subjects gently. English, at most 120 words, "
                        + "no title, no markdown.";
                text = ai.ask("STORY", prompt);
            } catch (AIServiceException e) {
                text = null;
            }
            if (text == null || text.trim().isEmpty()) {
                text = fallbackStory(c.getSpecies(), c.getName(), chapterNo);
                fromAI = false;   // so the user can see the AI was not used
            } else {
                text = text.trim();
            }

            StoryChapter chapter = new StoryChapter(username, chapterNo, level, text, fromAI);
            addChapter(chapter);
            created[createdCount] = chapter;
            createdCount++;
        }

        // Return an array with exactly createdCount entries
        StoryChapter[] result = new StoryChapter[createdCount];
        for (int i = 0; i < createdCount; i++) {
            result[i] = created[i];
        }
        return result;
    }

    public StoryChapter[] getChapters(String username) {
        StoryChapter[] result = new StoryChapter[countFor(username)];
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (chapters[i].getUsername().equals(username)) {
                result[n] = chapters[i];
                n++;
            }
        }
        // Insertion sort by chapterNo (the file is normally already in order)
        for (int i = 1; i < n; i++) {
            StoryChapter key = result[i];
            int j = i - 1;
            while (j >= 0 && result[j].getChapterNo() > key.getChapterNo()) {
                result[j + 1] = result[j];
                j--;
            }
            result[j + 1] = key;
        }
        return result;
    }

    /** stories.txt: username|chapterNo|level|fromAI|text (text escaped) */
    public void loadAll() {
        chapters = new StoryChapter[500];
        count = 0;
        // A missing file means no stories
        String[] lines = FileManager.readLines(STORIES_FILE);
        if (lines == null) {
            return;
        }
        for (int i = 0; i < lines.length; i++) {
            if (lines[i] == null || lines[i].trim().isEmpty()) {
                continue;
            }
            // limit 5: the text is the last part
            String[] p = lines[i].split("\\|", 5);
            if (p.length != 5) {
                continue;   // broken line: skip, never crash
            }
            try {
                addChapter(new StoryChapter(p[0], Integer.parseInt(p[1].trim()),
                        Integer.parseInt(p[2].trim()), FileManager.unescape(p[4]),
                        Boolean.parseBoolean(p[3].trim())));
            } catch (NumberFormatException e) {
                // broken line: skip
            }
        }
    }

    public void saveAll() {
        String[] lines = new String[count];
        for (int i = 0; i < count; i++) {
            StoryChapter ch = chapters[i];
            lines[i] = ch.getUsername() + "|" + ch.getChapterNo() + "|" + ch.getLevel()
                    + "|" + ch.isFromAI() + "|" + FileManager.escape(ch.getText());
        }
        FileManager.writeLines(STORIES_FILE, lines, count);
    }

    // ------------------------------------------------------------------
    // Private helpers used by the methods above
    // ------------------------------------------------------------------

    private int countFor(String username) {
        int n = 0;
        for (int i = 0; i < count; i++) {
            if (chapters[i].getUsername().equals(username)) {
                n++;
            }
        }
        return n;
    }

    /** Adds a chapter; when the array is full it is replaced by a bigger one (manual copy). */
    private void addChapter(StoryChapter chapter) {
        if (count == chapters.length) {
            StoryChapter[] bigger = new StoryChapter[chapters.length * 2];
            for (int i = 0; i < count; i++) {
                bigger[i] = chapters[i];
            }
            chapters = bigger;
        }
        chapters[count] = chapter;
        count++;
    }

    /** First 150 characters of the student's latest chapter (used in the story prompt). */
    private String lastChapterSummary(String username) {
        StoryChapter[] mine = getChapters(username);
        if (mine.length == 0) {
            return "none yet, this is the beginning of the story";
        }
        String text = mine[mine.length - 1].getText();
        return text.length() > 150 ? text.substring(0, 150) + "..." : text;
    }

    // Offline fallback stories (used when the AI is down): original, written so they fit
    // every companion, chosen by chapterNo (loops after 10)
    private static final String[] STORIES = {
        "{name} blinked awake on the corner of your desk, next to a brand-new notebook. The pages smelled like adventure. Today, the two of you would begin.",
        "{name} tapped the page again and again until you finally looked up. A new study method had been invented: write it down, then rest on it. Strangely, it worked.",
        "Rain drummed on the window. {name} watched one drop race down the glass and decided that patience is a kind of studying too. By the time it reached the bottom, a hard idea suddenly made sense.",
        "{name} found an old bookmark under the desk. It read: small steps still count. {name} tucked it into the notebook, very proud.",
        "Late at night the desk lamp hummed softly. {name} sat on the stack of books, guarding them from the dark. 'Just ten more minutes,' you said. {name} nodded, which meant yes.",
        "A thunderstorm made {name} hide for a moment. Peeking out, {name} saw you still working and stepped back into the light. Courage, it turns out, is contagious.",
        "{name} nudged your water glass closer to remind you to rest. You laughed, stretched and drank some water. The next lesson went much better.",
        "One morning a mysterious box arrived. Inside was only a ribbon, and {name} was perfectly happy with that. Sometimes the best reward is enjoying what you have already earned.",
        "{name} climbed to the highest shelf and looked down at the room where you had spent so many hours. Everything looked smaller from up there, even the hardest problems. Look how far we have come.",
        "At last the notebook was full. {name} curled up on the final page, warm and content. A new notebook waited on the shelf, and both of you knew the story was only beginning."
    };

    /** Picks a preset story by chapter number and puts the companion's name in (species kept for later use). */
    private String fallbackStory(String species, String name, int chapterNo) {
        return STORIES[(chapterNo - 1) % STORIES.length].replace("{name}", name);
    }
}