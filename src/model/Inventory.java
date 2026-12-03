package model;

import exception.InvalidInputException;
import exception.InventoryFullException;

/**
 * STUB - a student's bag: at most CAPACITY items, stored in an array + counter.
 * Owner: Jianbao
 */
public class Inventory {

    public static final int CAPACITY = 5;

    private ShopItem[] items;
    private int count;

    public Inventory() {
        this.items = new ShopItem[CAPACITY];
        this.count = 0;
    }

    public void add(ShopItem item) throws InventoryFullException {
        // TODO(Jianbao): full -> InventoryFullException, otherwise put item at items[count]
    }

    /** slot starts from 0 */
    public ShopItem remove(int slot) throws InvalidInputException {
        // TODO(Jianbao): bad slot -> InvalidInputException; shift later items left, no gaps
        return null;
    }

    /** New array with exactly count items; getItems()[i] is slot i */
    public ShopItem[] getItems() {
        // TODO(Jianbao): copy items[0..count-1] into a new array
        return new ShopItem[0];
    }

    public int getCount() {
        // TODO(Jianbao)
        return 0;
    }

    public boolean isFull() {
        // TODO(Jianbao)
        return false;
    }
}
