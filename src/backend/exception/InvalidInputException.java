package backend.exception;

/**
 * Thrown when user input is invalid:
 * empty value, contains '|', wrong number format,
 * minutes not in 1-240, wrong mood, unknown item ID, etc.
 */

public class InvalidInputException extends Exception {     //extends = inheritence,  exception = parent class

    /** @param message the error message shown to the user */
    public InvalidInputException(String message) {
        super(message);
    }
    
}
