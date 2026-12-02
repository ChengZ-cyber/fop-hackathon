package backend.exception;

/**
 * Fail to Login
 * Username repeat
 * ApiServer
 * AuthException
 */

public class AuthException extends Exception {

    /** @param message the error message shown to the user */
    public AuthException(String message) {
        super(message);
    }

}
