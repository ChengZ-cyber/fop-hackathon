package model;

import exception.InvalidInputException;

/**
 * STUB - food gives the companion XP right away.
 * Owner: Jianbao
 */
public class Food extends ShopItem {

    private int xpValue;

    public Food(String id, String name, int price, int xpValue) {
        super(id, name, price);
        this.xpValue = xpValue;
    }

    public String getType() {
        return "FOOD";
    }

    public String getEffectText() {
        // TODO(Jianbao): e.g. "+20 XP"
        return "(stub) +XP";
    }

    public String use(Student s) throws InvalidInputException {
        // TODO(Jianbao): add xpValue to the student's companion
        return "(stub) Used " + getName();
    }

    public String toFileLine() {
        // TODO(Jianbao): FOOD|id|name|price|xpValue
        return "";
    }
}
