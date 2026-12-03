package service;

import exception.InsufficientCoinsException;
import exception.InvalidInputException;
import exception.InventoryFullException;
import model.Food;
import model.ShopItem;
import model.Student;
import model.Toy;

/**
 * STUB - the shop: buy items, admin add/remove, load/save shop.txt + inventory.txt.
 * Owner: Jianbao
 */
public class ShopManager {

    // TODO(Jianbao): ShopItem[] items + int count (see FRAMEWORK.md section 12 for the capacity)

    public ShopManager() {
        // TODO(Jianbao)
    }

    public ShopItem[] getItems() {
        // TODO(Jianbao): return the real shop items
        return new ShopItem[] {
            new Food("F001", "Dried Fish", 15, 20),
            new Toy("T001", "Yarn Ball", 30, "XP_BOOST")
        };
    }

    public String buy(Student s, String itemId)
            throws InsufficientCoinsException, InventoryFullException, InvalidInputException {
        // TODO(Jianbao): find item, check coins and inventory, spend coins, add to inventory
        return "(stub) Bought " + itemId;
    }

    public void addItem(String type, String name, int price, String valueOrEffect) throws InvalidInputException {
        // TODO(Jianbao): validate, auto ID (F001, T001...), add to items
    }

    public void removeItem(String itemId) throws InvalidInputException {
        // TODO(Jianbao): ID not found -> InvalidInputException; shift later items left
    }

    /** shop.txt + inventory.txt (puts items into each student's Inventory) */
    public void loadAll(UserManager um) {
        // TODO(Jianbao)
    }

    public void saveAll(UserManager um) {
        // TODO(Jianbao)
    }
}
