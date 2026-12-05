package model;

import exception.InvalidInputException;

/** Food gives the companion XP right away. */
public class Food extends ShopItem {

    private int xpValue;

    public Food(String id, String name, int price, int xpValue) {
        super(id, name, price);
        this.xpValue = xpValue;
    }
    /** Always "FOOD". */
    public String getType() {
        return "FOOD";
    }
    /** Text for the page, e.g. "+20 XP". */
    public String getEffectText() {
        return "+" + xpValue + " XP";
    }
    /** Adds XP to the companion. GameEngine has already checked that the companion is not null. */
    public String use(Student s) throws InvalidInputException {
        s.getCompanion().addXp(xpValue);
        return s.getCompanion().getName() + " ate " + getName() + "! +" + xpValue + " XP";
    }
    /** Line for shop.txt / inventory.txt: FOOD|id|name|price|xpValue */
    public String toFileLine() {
        return "FOOD|" + getId() + "|" + getName() + "|" + getPrice() + "|" + xpValue;
    }
}
