package service;

import ai.AIHelper;
import model.StoryChapter;
import model.Student;

/**
 * STUB - story chapters: generate (AI + offline fallback), load/save stories.txt.
 * Owner: Jiahao
 */
public class StoryManager {

    private AIHelper ai;
    // TODO(Jiahao): StoryChapter[] chapters + int count (see FRAMEWORK.md section 12 for the capacity)

    public StoryManager(AIHelper ai) {
        this.ai = ai;
    }

    /** One chapter per level from fromLevel+1 to toLevel; catches AIServiceException inside -> fallback */
    public StoryChapter[] generateChapters(Student s, int fromLevel, int toLevel, String recentSubjects) {
        // TODO(Jiahao): ai.ask("STORY", ...), offline chapters when the AI fails
        return new StoryChapter[0];
    }

    public StoryChapter[] getChapters(String username) {
        // TODO(Jiahao): return this student's chapters in order
        return new StoryChapter[] {
            new StoryChapter(username, 1, 2, "(stub) Once upon a time, a small companion opened its eyes...", false)
        };
    }

    /** stories.txt: username|chapterNo|level|fromAI|text (text escaped) */
    public void loadAll() {
        // TODO(Jiahao)
    }

    public void saveAll() {
        // TODO(Jiahao)
    }
}
