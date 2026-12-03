package exception;

/**
 * Thrown when a student's inventory already holds Inventory.CAPACITY (5) items.
 * Thrown by: Inventory.add / ShopManager.buy (owner: Jianbao)
 * Caught by: ApiServer (shown on the web page as "InventoryFullException: message")
 */
public class InventoryFullException extends Exception {

    /** @param message the error message shown to the user */
    public InventoryFullException(String message) {
        super(message);
    }

}
