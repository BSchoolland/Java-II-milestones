package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import com.bschoolland.models.Armor;
import com.bschoolland.models.Health;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Manages the store inventory for the Game Item Shop.
 * Provides functionality to initialize inventory, add products,
 * remove products, search, update, and retrieve the entire inventory.
 * Supports dependency injection of initial inventory for testability.
 * <p>
 * Thread Safety: All public methods that read or modify the inventory
 * are {@code synchronized} so that a single {@code InventoryManager}
 * instance can be safely shared across multiple {@link ServerWorker}
 * threads without data corruption or race conditions.
 *
 * @author Benjamin Schoolland
 * @version 3.0
 */
public class InventoryManager {

    /** The list of salable products available in the store inventory. */
    private final List<SalableProduct> inventory;

    /** The next available ID to assign to a new product. */
    private int nextId;

    /**
     * Constructs a new InventoryManager with an injected initial inventory.
     * Makes a defensive copy of the provided list and computes the next available ID.
     *
     * @param initialInventory the list of products to initialize the inventory with
     */
    public InventoryManager(List<SalableProduct> initialInventory) {
        this.inventory = new ArrayList<>(initialInventory);
        this.nextId = computeNextId(this.inventory);
    }

    /**
     * Constructs a new InventoryManager with an empty inventory.
     * Used by the application; call {@link #initializeInventory()} to populate sample data.
     */
    public InventoryManager() {
        this.inventory = new ArrayList<>();
        this.nextId = 1;
        initializeInventory();
    }

    /**
     * Computes the next available ID based on the maximum ID in the given list.
     *
     * @param items the list of products to scan
     * @return the next available ID (max ID + 1)
     */
    private int computeNextId(List<SalableProduct> items) {
        int maxId = 0;
        for (SalableProduct p : items) {
            if (p.getId() > maxId) maxId = p.getId();
        }
        return maxId + 1;
    }

    /**
     * Initializes the store inventory with the initial set of products.
     * Includes 2 weapons, 2 armor pieces, and 2 health items.
     */
    private void initializeInventory() {
        addProduct(new Weapon("Flame Sword",
                "A blazing sword forged in dragon fire",
                150.00, 5, 35));
        addProduct(new Weapon("Shadow Dagger",
                "A swift dagger that strikes from the darkness",
                85.00, 8, 20));
        addProduct(new Armor("Iron Shield",
                "A sturdy shield made of tempered iron",
                120.00, 4, 30));
        addProduct(new Armor("Dragon Scale Chestplate",
                "Legendary armor crafted from dragon scales",
                250.00, 3, 50));
        addProduct(new Health("Healing Potion",
                "A crimson potion that restores vitality",
                25.00, 15, 50));
        addProduct(new Health("Elixir of Life",
                "A rare elixir that fully restores health",
                75.00, 5, 100));
    }

    /**
     * Adds a salable product to the inventory.
     * If the product's ID is 0 or already exists in the inventory,
     * a new unique ID is assigned. If the ID is positive and unused,
     * the product keeps its ID and nextId is advanced if necessary.
     * <p>
     * This method is synchronized to prevent concurrent modification
     * of the inventory list and the nextId counter.
     *
     * @param product the product to add to inventory
     */
    public synchronized void addProduct(SalableProduct product) {
        if (product == null) {
            return;
        }
        int id = product.getId();
        if (id == 0 || findProductById(id) != null) {
            product.setId(nextId);
            nextId++;
        } else {
            if (id >= nextId) {
                nextId = id + 1;
            }
        }
        inventory.add(product);
    }

    /**
     * Removes a salable product from the inventory by its ID.
     * <p>
     * This method is synchronized to prevent concurrent modification
     * of the inventory list.
     *
     * @param id the ID of the product to remove
     * @return {@code true} if the product was found and removed, {@code false} otherwise
     */
    public synchronized boolean removeProduct(int id) {
        for (int i = 0; i < inventory.size(); i++) {
            if (inventory.get(i).getId() == id) {
                inventory.remove(i);
                return true;
            }
        }
        return false;
    }

    /**
     * Finds a product in the inventory by its unique ID.
     * <p>
     * This method is synchronized to ensure a consistent read
     * of the inventory list during iteration.
     *
     * @param id the ID to search for
     * @return the matching {@link SalableProduct}, or {@code null} if not found
     */
    public synchronized SalableProduct findProductById(int id) {
        for (SalableProduct p : inventory) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    /**
     * Searches for products whose names contain the given term (case-insensitive).
     * <p>
     * This method is synchronized to ensure a consistent read
     * of the inventory list during iteration.
     *
     * @param name the search term
     * @return a list of matching products
     */
    public synchronized List<SalableProduct> searchProductsByName(String name) {
        List<SalableProduct> results = new ArrayList<>();
        String lowerName = name.toLowerCase();
        for (SalableProduct p : inventory) {
            if (p.getName().toLowerCase().contains(lowerName)) {
                results.add(p);
            }
        }
        return results;
    }

    /**
     * Updates a product's fields by ID. Only provided (non-null for strings,
     * non-negative for numbers) fields are updated.
     * <p>
     * This method is synchronized to prevent concurrent modification
     * while updating product fields.
     *
     * @param id          the ID of the product to update
     * @param name        the new name, or {@code null} to keep unchanged
     * @param description the new description, or {@code null} to keep unchanged
     * @param price       the new price, or -1 to keep unchanged
     * @param quantity    the new quantity, or -1 to keep unchanged
     */
    public synchronized void updateProduct(int id, String name, String description, double price, int quantity) {
        SalableProduct p = findProductById(id);
        if (p == null) {
            return;
        }
        if (name != null) {
            p.setName(name);
        }
        if (description != null) {
            p.setDescription(description);
        }
        if (price >= 0) {
            p.setPrice(price);
        }
        if (quantity >= 0) {
            p.setQuantity(quantity);
        }
    }

    /**
     * Returns a defensive copy of the entire inventory.
     * <p>
     * This method is synchronized to ensure a consistent snapshot
     * of the inventory is returned.
     *
     * @return a new list containing all salable products in inventory
     */
    public synchronized List<SalableProduct> getInventory() {
        return new ArrayList<>(inventory);
    }

    /**
     * Returns the number of products in the inventory.
     * <p>
     * This method is synchronized to ensure a consistent read.
     *
     * @return the inventory size
     */
    public synchronized int getInventorySize() {
        return inventory.size();
    }

    /**
     * Returns the product at the specified index.
     * <p>
     * This method is synchronized to prevent access during
     * concurrent modification of the list.
     *
     * @param index the zero-based index of the product
     * @return the {@link SalableProduct} at the given index, or {@code null} if invalid
     */
    public synchronized SalableProduct getProduct(int index) {
        if (index < 0 || index >= inventory.size()) {
            return null;
        }
        return inventory.get(index);
    }

    /**
     * Sorts the inventory using the specified comparator.
     * <p>
     * This method is synchronized to prevent reads during the sort.
     *
     * @param comparator the {@link Comparator} to determine the sort order
     */
    public synchronized void sortInventory(Comparator<SalableProduct> comparator) {
        Collections.sort(inventory, comparator);
    }
}
