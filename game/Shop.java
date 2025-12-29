package game;

import model.characters.Character;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {
    
    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי
    
    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }
    
    // ============================================================
    // TODO: ניהול מלאי החנות
    // ============================================================
    
    /**
     * TODO: מימוש addItemToShop
     * מוסיף פריט לחנות עם כמות מסוימת.
     * 
     * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        boolean found = false;
        for (Item existingItem : inventory) {
            if (existingItem.getName().equals(item.getName())) {
                found = true;
                break;
            }
        }
        if (!found) {
            inventory.add(item);
        }
        int currentStock = stock.getOrDefault(item.getName(), 0);
        stock.put(item.getName(), currentStock + quantity);
    }
    
    /**
     * TODO: מימוש getAvailableItems
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * 
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        ArrayList<Item> it = new ArrayList<>();
        for (Item item : inventory) {
            if (stock.getOrDefault(item.getName(), 0) > 0) {
                it.add(item);
            }
        }
        return it;
    }
    
    /**
     * TODO: מימוש getItemsByCategory
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * 
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> res = new ArrayList<>();
        for (Item item : getAvailableItems()) {
            switch (category.toLowerCase()) {
                case "weapon":
                    if (item instanceof Weapon) res.add(item);
                case "armor":
                    if (item instanceof Armor) res.add(item);
                case "potion":
                    if (item instanceof Potion) res.add(item);
            }
            break;
        }
        return res;
    }
    
    // ============================================================
    // TODO: קנייה ומכירה
    // ============================================================
    
    /**
     * TODO: מימוש buyItem
     * השחקן קונה פריט מהחנות.
     * 
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName) 
            throws ItemNotFoundException, InsufficientGoldException, 
                   InventoryFullException {
        Item buyit = null;
        for (Item item : inventory) {
            if (item.getName()==itemName) {
                buyit = item;
                break;
            }
        }

        if (stock.getOrDefault(itemName, 0) <= 0) {
            throw new ItemNotFoundException(itemName);
        }

        int price = buyit.getBuyPrice();
        if (customer.getGold() < price) {
            throw new InsufficientGoldException(price, customer.getGold());
        }

        customer.spendGold(price);
        customer.addItem(buyit);
        stock.put(itemName, stock.get(itemName) - 1);
        return buyit;
    }
    
    /**
     * TODO: מימוש sellItem
     * השחקן מוכר פריט לחנות.
     * 
     * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
     * @throws InvalidActionException אם הפריט לא ניתן למכירה
     */
    public int sellItem(Character seller, String itemName) 
            throws ItemNotFoundException {
        Item itemToSell = seller.removeItem(itemName);

        if (!itemToSell.isSellable()) {
            // Return item to seller and throw
            try {
                seller.addItem(itemToSell);
            } catch (InventoryFullException e) {
                // Should not happen
            }
            throw new ItemNotFoundException(itemName);
        }

        int sellPrice = itemToSell.getSellPrice();
        seller.addGold(sellPrice);

        // Add to shop inventory
        addItemToShop(itemToSell, 1);

        return sellPrice;
    }
    
    /**
     * TODO: מימוש getItemStock
     * מחזיר את כמות המלאי של פריט מסוים.
     * 
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        return stock.getOrDefault(itemName, 0);
    }
    
    /**
     * TODO: מימוש getTotalValue
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * 
     * @return הערך הכולל
     */
    public int getTotalValue() {
        int tot = 0;
        for (Item item : inventory) {
            int quantity = stock.getOrDefault(item.getName(), 0);
            tot += item.getBuyPrice() * quantity;
        }
        return tot;
    }
    
    // ============================================================
    // TODO: דוחות (שימוש ב-HashMap)
    // ============================================================
    
    /**
     * TODO: מימוש getInventoryReport
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * 
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        HashMap<String, String> report = new HashMap<>();
        for (Item item : inventory) {
            int quantity = stock.getOrDefault(item.getName(), 0);
            report.put(item.getName(), String.format("price:" + item.getBuyPrice() + "stock:"+  quantity));
        }
        return report;
    }
    
    /**
     * TODO: מימוש getPriceComparison
     * משווה מחירים בין קנייה למכירה.
     * 
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        HashMap<String, int[]> comp = new HashMap<>();
        for (Item item : inventory) {
            int[] prices = new int[] { item.getBuyPrice(), item.getSellPrice() };
            comp.put(item.getName(), prices);
        }
        return comp;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getUniqueItemCount() {
        return inventory.size();
    }
    
    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
            name, getUniqueItemCount(), getTotalItemCount());
    }
}
