package service;

import exception.InsufficientCoinsException;
import exception.InvalidInputException;
import exception.InventoryFullException;
import model.Food;
import model.Inventory;
import model.ShopItem;
import model.Student;
import model.Toy;

/**
 * The shop: buy items, admin add/remove, load/save shop.txt + inventory.txt.
 * Items are kept in a plain array + counter 
 */
public class ShopManager {

    private static final int MAX_NAME_LENGTH = 20;
    private static final int MAX_ITEMS = 50;
    private static final String SHOP_FILE = "data" + java.io.File.separator + "shop.txt";
    private static final String INVENTORY_FILE = "data" + java.io.File.separator + "inventory.txt";

    private ShopItem[] items;
    private int itemCount;

    // Next number for auto IDs (F001, F002... / T001, T002...). loadAll moves them
    // past the highest existing ID so a restart never creates a duplicate ID.
    private int nextFoodNumber;
    private int nextToyNumber;
    
    public ShopManager() {
        items = new ShopItem[MAX_ITEMS];
        itemCount = 0;
        nextFoodNumber = 1;
        nextToyNumber = 1;
    }

    public ShopItem[] getItems() {
        ShopItem[] result = new ShopItem[itemCount];
        for (int i = 0; i < itemCount; i++) {
            result[i] = items[i];
        }
        return result;
    }
    /**
     * Buys an item. ALL checks come first; coins are only taken when every
     * check has passed, so a failed purchase never costs the student anything.
     */
    public String buy(Student s, String itemId)
            throws InsufficientCoinsException, InventoryFullException, InvalidInputException {
        // Check 1: the item must exist
        ShopItem item = findItem(itemId);
        if (item == null) {
            throw new InvalidInputException("Item not found.");
        }
        // Check 2: the student must have enough coins
        if (s.getCoins() < item.getPrice()) {
            int missing = item.getPrice() - s.getCoins();
            throw new InsufficientCoinsException("You need " + missing + " more coins.");
        }
        // Check 3: the bag must have a free slot
        if (s.getInventory().isFull()) {
            throw new InventoryFullException("Your bag is full ("
                    + s.getInventory().getCount() + "/" + Inventory.CAPACITY + ").");
        }
        // every check passed -> now change data
        s.spendCoins(item.getPrice());
        s.getInventory().add(item);
        return "You bought " + item.getName() + "!";
    }
    /** Admin: add a new FOOD or TOY. Any bad input -> InvalidInputException. */
    public void addItem(String type, String name, int price, String valueOrEffect) throws InvalidInputException {
        if (type == null || (!type.equals("FOOD") && !type.equals("TOY"))) {
            throw new InvalidInputException("Type must be FOOD or TOY.");
        }
        if (name == null || name.trim().equals("")) {
            throw new InvalidInputException("Name cannot be empty.");
        }
        name = name.trim();
        // '|' separates the fields in shop.txt, and a line break would split one item
        // into two lines, so neither is allowed in a name.
        if (name.indexOf('|') != -1 || name.indexOf('\n') != -1 || name.indexOf('\r') != -1) {
            throw new InvalidInputException("Name cannot contain '|' or line breaks.");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidInputException("Name cannot be longer than " + MAX_NAME_LENGTH + " characters.");
        }
        if (price <= 0) {
            throw new InvalidInputException("Price must be greater than 0.");
        }
        if (valueOrEffect == null) {
            throw new InvalidInputException("Value or effect is required.");
        }
        valueOrEffect = valueOrEffect.trim();
        if (itemCount >= MAX_ITEMS) {
            throw new InvalidInputException("The shop is full (" + MAX_ITEMS + " items).");
        }

        ShopItem newItem;
        if (type.equals("FOOD")) {
            int xp;
            // parseInt throws NumberFormatException for text like "abc";
            // we catch it and report a clear InvalidInputException instead.
            try {
                xp = Integer.parseInt(valueOrEffect);
            } catch (NumberFormatException e) {
                throw new InvalidInputException("XP value must be a number.");
            }
            if (xp <= 0) {
                throw new InvalidInputException("XP value must be greater than 0.");
            }
            newItem = new Food(makeId('F', nextFoodNumber), name, price, xp);
            nextFoodNumber++;
        } else {
            if (!isValidEffect(valueOrEffect)) {
                throw new InvalidInputException("Effect must be XP_BOOST, COIN_BOOST or STREAK_SHIELD.");
            }
            newItem = new Toy(makeId('T', nextToyNumber), name, price, valueOrEffect);
            nextToyNumber++;
        }
        items[itemCount] = newItem;
        itemCount++;
    }
    /**
     * Admin: remove an item from the shop and shift later items left.
     * Copies already in students' bags are not affected (a bag stores the whole item).
     */
    public void removeItem(String itemId) throws InvalidInputException {
        int index = -1;
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getId().equals(itemId)) {
                index = i;
                break;
            }
        }
        if (index == -1) {
            throw new InvalidInputException("Item not found.");
        }
        // shift every later item one step left so there is no gap
        for (int i = index; i < itemCount - 1; i++) {
            items[i] = items[i + 1];
        }
        items[itemCount - 1] = null;
        itemCount--;
    }

    /** shop.txt + inventory.txt (puts items into each student's Inventory) */
    public void loadAll(UserManager um) {
        items = new ShopItem[MAX_ITEMS];
        itemCount = 0;
        nextFoodNumber = 1;
        nextToyNumber = 1;

        // 1) shop.txt: TYPE|id|name|price|valueOrEffect
        String[] shopLines = FileManager.readLines(SHOP_FILE);
        for (int i = 0; i < shopLines.length; i++) {
            ShopItem item = parseItem(shopLines[i]);
            if (item == null) {
                System.out.println("Warning: bad line in shop.txt skipped: " + shopLines[i]);
                continue;
            }
            if (itemCount >= MAX_ITEMS) {
                System.out.println("Warning: shop is full, skipped: " + shopLines[i]);
                continue;
            }
            items[itemCount] = item;
            itemCount++;
            updateNextNumbers(item.getId());
        }

        // 2) inventory.txt: username|TYPE|id|name|price|valueOrEffect
        String[] invLines = FileManager.readLines(INVENTORY_FILE);
        for (int i = 0; i < invLines.length; i++) {
            int bar = invLines[i].indexOf('|');
            if (bar <= 0) {
                System.out.println("Warning: bad line in inventory.txt skipped: " + invLines[i]);
                continue;
            }
            String username = invLines[i].substring(0, bar);
            ShopItem item = parseItem(invLines[i].substring(bar + 1));
            if (item == null) {
                System.out.println("Warning: bad item in inventory.txt skipped: " + invLines[i]);
                continue;
            }
            // An ID that is still in a bag must never be handed out again,
            // even if the shop no longer sells that item.
            updateNextNumbers(item.getId());
            Student s = um.findStudent(username);
            if (s == null) {
                System.out.println("Warning: unknown student '" + username + "' in inventory.txt, skipped.");
                continue;
            }
            try {
                s.getInventory().add(item);
            } catch (InventoryFullException e) {
                System.out.println("Warning: bag of '" + username + "' is full, item skipped.");
            }
        }
    }

    public void saveAll(UserManager um) {
        String[] shopLines = new String[itemCount];
        for (int i = 0; i < itemCount; i++) {
            shopLines[i] = items[i].toFileLine();
        }
        FileManager.writeLines(SHOP_FILE, shopLines, itemCount);

        // count the lines first, then fill an array of exactly that size
        Student[] students = um.getAllStudents();
        int total = 0;
        for (int i = 0; i < students.length; i++) {
            total += students[i].getInventory().getCount();
        }
        String[] invLines = new String[total];
        int n = 0;
        for (int i = 0; i < students.length; i++) {
            ShopItem[] bag = students[i].getInventory().getItems();
            for (int j = 0; j < bag.length; j++) {
                invLines[n] = students[i].getUsername() + "|" + bag[j].toFileLine();
                n++;
            }
        }
        FileManager.writeLines(INVENTORY_FILE, invLines, total);
    }

// ---------------- private helpers ----------------

    /** Linear search for an item by ID; returns null if not found. */
    private ShopItem findItem(String itemId) {
        for (int i = 0; i < itemCount; i++) {
            if (items[i].getId().equals(itemId)) {
                return items[i]; 
            }
        }
        return null;
    }

    /** True only for the three allowed toy effects. */
    private boolean isValidEffect(String effect) {
        return effect.equals("XP_BOOST") || effect.equals("COIN_BOOST")
                || effect.equals("STREAK_SHIELD");
    }

    /** Builds an ID: ('F', 1) -> "F001", ('T', 12) -> "T012" (number padded to 3 digits). */
    private String makeId(char prefix, int number) {
        String digits = "" + number;
        while (digits.length() < 3) {
            digits = "0" + digits;
        }
        return prefix + digits;
    }

    /** Builds a Food/Toy from "FOOD|F001|Dried Fish|15|20". Returns null if the line is bad. */
    private ShopItem parseItem(String line) {
        String[] p = FileManager.splitByPipe(line);
        if (p.length != 5) {
            return null;
        }
        try {
            int price = Integer.parseInt(p[3].trim());
            if (p[1].equals("") || p[2].equals("") || price <= 0) {
                return null;
            }
            if (p[0].equals("FOOD")) {
                int xp = Integer.parseInt(p[4].trim());
                if (xp <= 0) {
                    return null;
                }
                return new Food(p[1], p[2], price, xp);
            }
            if (p[0].equals("TOY") && isValidEffect(p[4].trim())) {
                return new Toy(p[1], p[2], price, p[4].trim());
            }
        } catch (NumberFormatException e) {
            // a non-number price or XP means a damaged line: skip it
            return null;
        }
        return null;
    }

    /** After loading an ID like F007, make sure the next new Food ID is F008 or higher. */
    private void updateNextNumbers(String id) {
        if (id.length() < 2) {
            return;
        }
        try {
            int number = Integer.parseInt(id.substring(1));
            if (id.charAt(0) == 'F' && number >= nextFoodNumber) {
                nextFoodNumber = number + 1;
            } else if (id.charAt(0) == 'T' && number >= nextToyNumber) {
                nextToyNumber = number + 1;
            }
        } catch (NumberFormatException e) {
            // ID not in F001 / T001 style: ignore
        }
    }
}
