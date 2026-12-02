package backend.exception;

/**
 * Thrown when AI service is error:
 * No API key, Network disconnect, HTTP error, Response parsing failed | 
 * Every service that uses AI (switch to fallback)
 * AIServiceException
 */

public class AIServiceException extends Exception {

    /** @param message the error message shown to the user */
    public AIServiceException(String message) {
        super(message);
    }

}
