package utils;

import model.characters.Character;
import model.items.Item;
import java.util.ArrayList;
import java.util.Comparator;


public class GameUtils {

    public static void sortItemsByPrice(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item a, Item b) {
                int priceA = a.getBuyPrice();
                int priceB = b.getBuyPrice();
                return Integer.compare(priceA, priceB);
            }
        });
    }

    public static void sortItemsByPriceDescending(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item first, Item second) {
                return second.getBuyPrice() - first.getBuyPrice();
            }
        });
    }

    public static void sortItemsByRarity(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item itemA, Item itemB) {
                int rankA = itemA.getRarity().ordinal();
                int rankB = itemB.getRarity().ordinal();
                return rankA - rankB;
            }
        });
    }

    public static void sortItemsByName(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item o1, Item o2) {
                // Используем встроенный compareTo у строк
                return o1.getName().compareToIgnoreCase(o2.getName());
            }
        });
    }

    public static void sortItemsByWeight(ArrayList<Item> items) {
        items.sort(new Comparator<Item>() {
            @Override
            public int compare(Item obj1, Item obj2) {
                return Integer.compare(obj1.getWeight(), obj2.getWeight());
            }
        });
    }

    public static void sortCharactersByHealth(ArrayList<Character> characters) {
        characters.sort(new Comparator<Character>() {
            @Override
            public int compare(Character c1, Character c2) {
                // Логика та же, но через явное получение статов
                int h1 = c1.getCurrentHealth();
                int h2 = c2.getCurrentHealth();
                return Integer.compare(h1, h2);
            }
        });
    }

    public static void sortCharactersByLevel(ArrayList<Character> characters) {
        characters.sort(new Comparator<Character>() {
            @Override
            public int compare(Character hero1, Character hero2) {
                // Сортировка по убыванию уровня
                return Integer.compare(hero2.getLevel(), hero1.getLevel());
            }
        });
    }

    public interface ItemFilter {
        boolean accept(Item item);
    }

    public static ArrayList<Item> filterItems(ArrayList<Item> items, ItemFilter filter) {
        ArrayList<Item> filteredList = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            Item current = items.get(i);
            if (filter.accept(current)) {
                filteredList.add(current);
            }
        }
        return filteredList;
    }

    public static ArrayList<Item> filterAffordableItems(ArrayList<Item> items, int budget) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item target) {
                return target.getBuyPrice() <= budget;
            }
        });
    }

    public static ArrayList<Item> filterByRarity(ArrayList<Item> items, Item.ItemRarity minRarity) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item it) {
                // Сравниваем уровни редкости
                return it.getRarity().ordinal() >= minRarity.ordinal();
            }
        });
    }

    public static ArrayList<Item> filterLightItems(ArrayList<Item> items, int threshold) {
        return filterItems(items, new ItemFilter() {
            @Override
            public boolean accept(Item item) {
                return item.getWeight() <= threshold;
            }
        });
    }

    public static Item findBestItem(ArrayList<Item> items, Comparator<Item> comp) {
        if (items == null || items.isEmpty()) return null;

        Item winner = items.get(0);
        for (Item candidate : items) {
            if (comp.compare(candidate, winner) > 0) {
                winner = candidate;
            }
        }
        return winner;
    }

    public static int calculateTotalWeight(ArrayList<Item> items) {
        int weightSum = 0;
        for (Item it : items) {
            weightSum += it.getWeight();
        }
        return weightSum;
    }

    public static int calculateTotalValue(ArrayList<Item> items) {
        int cashAccumulator = 0;
        for (Item item : items) {
            cashAccumulator += item.getSellPrice();
        }
        return cashAccumulator;
    }
}