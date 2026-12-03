package model;

import exception.InvalidInputException;

/**
 * STUB - a toy gives a buff: XP_BOOST, COIN_BOOST or STREAK_SHIELD.
 * Owner: Jianbao
 */
public class Toy extends ShopItem {

    private String effect;

    public Toy(String id, String name, int price, String effect) {
        super(id, name, price);
        this.effect = effect;
    }

    public String getType() {
        return "TOY";
    }

    public String getEffectText() {
        // TODO(Jianbao): e.g. "Next study XP x1.5"
        return "(stub) buff";
    }

    public String use(Student s) throws InvalidInputException {
        // TODO(Jianbao): turn on the buff; already active -> InvalidInputException
        return "(stub) Used " + getName();
    }

    public String toFileLine() {
        // TODO(Jianbao): TOY|id|name|price|effect
        return "";
    }
}
