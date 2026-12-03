package service;

import ai.AIHelper;
import exception.AIServiceException;
import exception.DailyLimitExceededException;
import exception.InvalidInputException;
import model.StudyLog;
import model.StudyResult;
import model.Student;

/**
 * STUB - game rules: XP, logging study, next day, using items, AI study parsing.
 * Owner: Jiahao
 */
public class GameEngine {

    public static final int DAILY_LIMIT = 240;

    private StoryManager storyManager;
    private AIHelper ai;
    // TODO(Jiahao): StudyLog[] logs + int logCount (see FRAMEWORK.md section 12 for the capacity)

    public GameEngine(StoryManager storyManager, AIHelper ai) {
        this.storyManager = storyManager;
        this.ai = ai;
    }

    /** Returns {subject, minutes, mood} */
    public String[] parseStudyText(String text) throws AIServiceException, InvalidInputException {
        // TODO(Jiahao): ai.ask("PARSE", ...), check exactly 3 parts, minutes is a number, mood is valid
        return new String[] { "Java", "60", "HAPPY" };
    }

    public StudyResult logStudy(Student s, String subject, int minutes, String mood)
            throws InvalidInputException, DailyLimitExceededException {
        // TODO(Jiahao): no companion -> InvalidInputException; XP / coin rules (FRAMEWORK.md section 3);
        //               daily limit; level up -> storyManager.generateChapters; reaction via AI or fallback
        StudyResult result = new StudyResult();
        result.setMessage("+12 XP, +6 coins");
        result.setXpEarned(12);
        result.setCoinsEarned(6);
        result.setReaction("(stub) Hmph, not bad... for a human.");
        return result;
    }

    /** Returns a message for the user */
    public String nextDay(Student s) {
        // TODO(Jiahao): streak / shield rules, day++, todayMinutes = 0
        return "(stub) A new day begins.";
    }

    /** slot starts from 0 */
    public StudyResult useItem(Student s, int slot) throws InvalidInputException {
        // TODO(Jiahao): no companion -> InvalidInputException; item.use(s) first, then inventory.remove(slot);
        //               Food may level up -> generate chapters
        StudyResult result = new StudyResult();
        result.setMessage("(stub) Item used.");
        return result;
    }

    /** New array with exactly the number of logs */
    public StudyLog[] getAllLogs() {
        // TODO(Jiahao)
        return new StudyLog[0];
    }

    public void loadLogs() {
        // TODO(Jiahao): study_logs.txt
    }

    public void saveLogs() {
        // TODO(Jiahao): study_logs.txt
    }
}
