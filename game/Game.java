package game;

import model.characters.*;
import model.characters.Character;
import model.items.*;
import model.exceptions.*;
import java.util.Scanner;
import java.util.ArrayList;

public class Game {

    private Character mainHero;
    private DungeonMap worldMap;
    private Shop merchantShop;
    private Scanner userInput;
    private boolean isRunning;

    public Game() {
        this.userInput = new Scanner(System.in);
        this.isRunning = false;
    }

    public void start() {
        System.out.println("=================================");
        System.out.println("  Welcome to Dungeon Adventure!");
        System.out.println("=================================\n");

        setupHero();
        buildWorld();
        setupStore();

        isRunning = true;
        mainLoop();
    }

    private void setupHero() {
        System.out.print("Enter your character name: ");
        String heroName = userInput.nextLine().trim();
        if (heroName.isEmpty()) heroName = "Hero";

        System.out.println("\nChoose your class:");
        System.out.println("1. Warrior - High HP and defense, uses rage");
        System.out.println("2. Mage - High mana, powerful spells");
        System.out.println("3. Archer - Critical hits, ranged attacks");
        System.out.print("Your choice: ");

        int typeSelection = fetchInput();

        if (typeSelection == 1) {
            mainHero = new Warrior(heroName);
            System.out.println("\nYou are now a Warrior!");
        } else if (typeSelection == 2) {
            mainHero = new Mage(heroName);
            System.out.println("\nYou are now a Mage!");
        } else if (typeSelection == 3) {
            mainHero = new Archer(heroName);
            System.out.println("\nYou are now an Archer!");
        } else {
            mainHero = new Warrior(heroName);
            System.out.println("\nInvalid choice. Defaulting to Warrior.");
        }

        mainHero.addGold(100);
    }

    private void buildWorld() {
        worldMap = new DungeonMap();

        GameLocation loc1 = new GameLocation("entrance", "Dungeon Entrance", "The entrance to the dark dungeon.", 1);
        GameLocation loc2 = new GameLocation("hallway", "Dark Hallway", "A long, dark hallway.", 2);
        GameLocation loc3 = new GameLocation("armory", "Abandoned Armory", "An old armory.", 2);
        GameLocation loc4 = new GameLocation("treasury", "Treasure Room", "Glittering gold and gems.", 3);
        GameLocation loc5 = new GameLocation("throne", "Throne Room", "The dark lord awaits.", 5);

        worldMap.addLocation(loc1);
        worldMap.addLocation(loc2);
        worldMap.addLocation(loc3);
        worldMap.addLocation(loc4);
        worldMap.addLocation(loc5);

        try {
            worldMap.connectLocations("entrance", "hallway");
            worldMap.connectLocations("hallway", "armory");
            worldMap.connectLocations("hallway", "treasury");
            worldMap.connectLocations("treasury", "throne");
        } catch (InvalidActionException err) {
            System.out.println("Map Error: " + err.getMessage());
        }

        worldMap.setStartLocation("entrance");
        worldMap.setBossLocation("throne");

        loc3.addLoot(new Weapon("Rusty Sword", "Old sword", 5, 20, Item.ItemRarity.COMMON, 5, 10, Weapon.WeaponType.SWORD));
        loc4.addLoot(new Potion("Health Potion", "Heals 30", 15, Item.ItemRarity.COMMON, Potion.PotionType.HEALTH, 30, 1));
    }

    private void setupStore() {
        merchantShop = new Shop("Village Shop");

        merchantShop.addItemToShop(new Weapon("Iron Sword", "Sturdy", 6, 50, Item.ItemRarity.COMMON, 8, 15, Weapon.WeaponType.SWORD), 3);
        merchantShop.addItemToShop(new Weapon("Battle Axe", "Heavy", 10, 75, Item.ItemRarity.UNCOMMON, 12, 20, Weapon.WeaponType.AXE), 2);
        merchantShop.addItemToShop(new Armor("Leather Helmet", "Head protection", 2, 30, Item.ItemRarity.COMMON, 5, Armor.ArmorSlot.HEAD), 3);
        merchantShop.addItemToShop(new Potion("Health Potion", "Restores 30", 20, Item.ItemRarity.COMMON, Potion.PotionType.HEALTH, 30, 1), 10);
    }

    private void mainLoop() {
        while (isRunning) {
            showOptions();
            int cmd = fetchInput();
            processCommand(cmd);
        }
        System.out.println("\nThanks for playing!");
    }

    private void showOptions() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Profile");
        System.out.println("2. Bag");
        System.out.println("3. Travel");
        System.out.println("4. Market");
        System.out.println("5. Fight");
        System.out.println("6. Quit");
        System.out.print("Action: ");
    }

    private int fetchInput() {
        try {
            return Integer.parseInt(userInput.nextLine().trim());
        } catch (Exception e) {
            return -1;
        }
    }

    private void processCommand(int cmd) {
        switch (cmd) {
            case 1 -> displayHero();
            case 2 -> displayBag();
            case 3 -> changeArea();
            case 4 -> enterStore();
            case 5 -> initiateCombat();
            case 6 -> isRunning = false;
            default -> System.out.println("Wrong input!");
        }
    }

    private void displayHero() {
        System.out.println("\n=== Hero Stats ===");
        System.out.println(mainHero.toString());
        System.out.println("Atk: " + mainHero.getBaseStrength());
        System.out.println("Def: " + mainHero.getTotalDefense());
    }

    private void displayBag() {
        ArrayList<Item> bagItems = mainHero.getInventory();
        System.out.println("\n=== Bag (" + bagItems.size() + "/" + mainHero.getMaxInventorySize() + ") ===");

        if (bagItems.isEmpty()) {
            System.out.println("Empty.");
        } else {
            for (int j = 0; j < bagItems.size(); j++) {
                System.out.println((j + 1) + ". " + bagItems.get(j).toString());
            }
        }
    }

    private void changeArea() {
        GameLocation currentPos = worldMap.getCurrentLocation();
        if (currentPos != null) System.out.println("\nYou are at: " + currentPos.getName());

        ArrayList<GameLocation> neighbors = worldMap.getAccessibleLocations();
        if (neighbors.isEmpty()) return;

        for (int k = 0; k < neighbors.size(); k++) {
            GameLocation l = neighbors.get(k);
            System.out.println((k + 1) + ". " + l.getName() + " [Danger: " + l.getDangerLevel() + "]");
        }

        System.out.print("Go to: ");
        int locIdx = fetchInput();

        if (locIdx > 0 && locIdx <= neighbors.size()) {
            GameLocation destination = neighbors.get(locIdx - 1);
            try {
                worldMap.moveTo(destination.getId());
                System.out.println("Moving to " + destination.getName());

                if (destination.hasLoot()) {
                    for (Item drop : destination.collectAllLoot()) {
                        try {
                            mainHero.addItem(drop);
                            System.out.println("Found: " + drop.getName());
                        } catch (InventoryFullException e) {
                            System.out.println("Bag full!");
                        }
                    }
                }
            } catch (InvalidActionException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void enterStore() {
        while (true) {
            System.out.println("\n--- " + merchantShop.getName() + " ---");
            System.out.println("1. Buy\n2. Sell\n3. Exit");
            int shopCmd = fetchInput();

            if (shopCmd == 1) {
                ArrayList<Item> wares = merchantShop.getAvailableItems();
                for (int i = 0; i < wares.size(); i++) {
                    System.out.println((i + 1) + ". " + wares.get(i).getName() + " (" + wares.get(i).getBuyPrice() + "g)");
                }
                int buyIdx = fetchInput();
                if (buyIdx > 0 && buyIdx <= wares.size()) {
                    try {
                        merchantShop.buyItem(mainHero, wares.get(buyIdx - 1).getName());
                    } catch (Exception e) {
                        System.out.println("Failed: " + e.getMessage());
                    }
                }
            } else if (shopCmd == 2) {
                ArrayList<Item> myItems = mainHero.getInventory();
                for (int i = 0; i < myItems.size(); i++) {
                    System.out.println((i + 1) + ". " + myItems.get(i).getName());
                }
                int sellIdx = fetchInput();
                if (sellIdx > 0 && sellIdx <= myItems.size()) {
                    try {
                        merchantShop.sellItem(mainHero, myItems.get(sellIdx - 1).getName());
                    } catch (Exception e) {
                        System.out.println("Error!");
                    }
                }
            } else break;
        }
    }

    private void initiateCombat() {
        int level = worldMap.getCurrentLocation() != null ? worldMap.getCurrentLocation().getDangerLevel() : 1;
        Character beast = Math.random() > 0.5 ? new Warrior("Orc") : new Archer("Bandit");

        for (int i = 1; i < level; i++) beast.gainExperience(100);

        BattleSystem arena = new BattleSystem(mainHero, beast);
        while (!arena.isBattleEnded()) {
            System.out.println("\nHero: " + mainHero.getCurrentHealth() + " HP | Enemy: " + beast.getCurrentHealth() + " HP");
            System.out.println("1. Atk 2. Skill 3. Run");
            int act = fetchInput();

            BattleAction.ActionType type = act == 2 ? BattleAction.ActionType.SPECIAL : (act == 3 ? BattleAction.ActionType.FLEE : BattleAction.ActionType.ATTACK);

            try {
                arena.queuePlayerAction(type);
                arena.queueAction(arena.generateEnemyAction());
                arena.processAllActions();
            } catch (Exception e) {
                System.out.println("Battle Error");
            }
        }

        if (arena.getWinner() == mainHero) {
            mainHero.gainExperience(level * 20);
            mainHero.addGold(level * 5);
        }
    }

    public static void main(String[] args) {
        new Game().start();
    }
}