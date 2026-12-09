package exception;

/**
 * Thrown when today's total study minutes would go over GameEngine.MAX_DAY_MINUTES (24 hours).
 * Thrown by: GameEngine.logStudy (owner: Jiahao)
 * Caught by: ApiServer (shown on the web page as "DailyLimitExceededException: message")
 */
public class DailyLimitExceededException extends Exception {

    /** @param message the error message shown to the user */
    public DailyLimitExceededException(String message) {
        super(message);
    }

}
