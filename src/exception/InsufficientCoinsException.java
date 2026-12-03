package exception;

/**
 * Thrown when a student does not have enough coins to buy a shop item.
 * Thrown by: ShopManager.buy (owner: Jianbao)
 * Caught by: ApiServer (shown on the web page as "InsufficientCoinsException: message")
 */
public class InsufficientCoinsException extends Exception {

    /** @param message the error message shown to the user */
    public InsufficientCoinsException(String message) {
        super(message);
    }

}
