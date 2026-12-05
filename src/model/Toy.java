package model;

import exception.InvalidInputException;

/** A toy gives a buff: XP_BOOST, COIN_BOOST or STREAK_SHIELD. */
public class Toy extends ShopItem {

    private String effect;

    public Toy(String id, String name, int price, String effect) {
        super(id, name, price);
        this.effect = effect;
    }
    /** Always "TOY". */
    public String getType() {
        return "TOY";
    }
    /**
     * Text for the page. A switch picks one case depending on the effect text;
     * switch on a String works in modern Java (like switch on an int).
     */
    public String getEffectText() {
        switch (effect) {
            case "XP_BOOST":
                return "Next study XP x1.5";
            case "COIN_BOOST":
                return "Next study coins x2";
            case "STREAK_SHIELD":
                return "Protects your streak for one missed day";
            default:
                return "Unknown effect";
        }
    }
    /**
     * Turns on the buff. If the same buff is already active we throw
     * InvalidInputException, so the item is not used up.
     */
    public String use(Student s) throws InvalidInputException {
        switch (effect) {
            case "XP_BOOST":
                if (s.hasXpBoost()) {
                    throw new InvalidInputException(getName() + " is already active.");
                }
                s.setXpBoost(true);
                return getName() + " used! Your next study gives x1.5 XP.";
            case "COIN_BOOST":
                if (s.hasCoinBoost()) {
                    throw new InvalidInputException(getName() + " is already active.");
                }
                s.setCoinBoost(true);
                return getName() + " used! Your next study gives x2 coins.";
            case "STREAK_SHIELD":
                if (s.hasStreakShield()) {
                    throw new InvalidInputException(getName() + " is already active.");
                }
                s.setStreakShield(true);
                return getName() + " used! Your streak is protected for one missed day.";
            default:
                throw new InvalidInputException("Unknown toy effect: " + effect);
        }
    }
    /** Line for shop.txt / inventory.txt: TOY|id|name|price|effect */
    public String toFileLine() {
        return "TOY|" + getId() + "|" + getName() + "|" + getPrice() + "|" + effect;
    }
}
