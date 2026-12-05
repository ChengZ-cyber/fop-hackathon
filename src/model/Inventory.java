package model;

import exception.InvalidInputException;
import exception.InventoryFullException;

/** A student's bag: at most CAPACITY items, stored in an array + counter. */
public class Inventory {

    public static final int CAPACITY = 5;

    private ShopItem[] items;
    private int count;

    public Inventory() {
        this.items = new ShopItem[CAPACITY];
        this.count = 0;
    }
    /** Adds an item at the first free slot; a full bag throws InventoryFullException. */
    public void add(ShopItem item) throws InventoryFullException {
        if (isFull()) {
            throw new InventoryFullException("Your bag is full (" + count + "/" + CAPACITY + ").");
        }
        items[count] = item;
        count++;
    }

    /** slot starts from 0 */
    public ShopItem remove(int slot) throws InvalidInputException {
        if (slot < 0 || slot >= count) {
            throw new InvalidInputException("Invalid slot.");
        }
        ShopItem removed = items[slot];
        for (int i = slot; i < count - 1; i++) {
            items[i] = items[i + 1];
        }
        items[count - 1] = null;
        count--;
        return removed;
    }

    /** New array with exactly count items; getItems()[i] is slot i */
    public ShopItem[] getItems() {
        ShopItem[] result = new ShopItem[count];
        for (int i = 0; i < count; i++) {
            result[i] = items[i];
        }
        return result;
    }
    /** How many items are in the bag right now. */
    public int getCount() {
        return count;
    }
    /** True when the bag has no free slot left. */
    public boolean isFull() {
        return count >= CAPACITY;
    }
}
