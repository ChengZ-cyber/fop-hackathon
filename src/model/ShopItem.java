package model;

import exception.InvalidInputException;

/**
 * STUB - base class for an item sold in the shop (Food or Toy).
 * Owner: Jianbao
 */
public abstract class ShopItem {

    private String id;
    private String name;
    private int price;

    public ShopItem(String id, String name, int price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getPrice() { return price; }

    /** "FOOD" or "TOY" */
    public abstract String getType();

    /** Text shown on the page, e.g. "+20 XP" or "Next study XP x1.5" */
    public abstract String getEffectText();

    /** Applies the item to the student; returns a message for the user */
    public abstract String use(Student s) throws InvalidInputException;

    /** One line for shop.txt / inventory.txt (format: FRAMEWORK.md section 8) */
    public abstract String toFileLine();
}
