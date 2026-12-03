package exception;

/**
 * Thrown when today's total study minutes would go over GameEngine.DAILY_LIMIT (240).
 * Thrown by: GameEngine.logStudy (owner: Jiahao)
 * Caught by: ApiServer (shown on the web page as "DailyLimitExceededException: message")
 */
public class DailyLimitExceededException extends Exception {

    /** @param message the error message shown to the user */
    public DailyLimitExceededException(String message) {
        super(message);
    }

}
