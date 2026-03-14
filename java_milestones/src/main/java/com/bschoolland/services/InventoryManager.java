package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import com.bschoolland.models.Armor;
import com.bschoolland.models.Health;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the store inventory for the Game Item Shop.
 * Provides functionality to initialize inventory, add products,
 * remove products, and retrieve the entire inventory.
 * This class is initialized when the StoreFront starts up.
 *
 * @author Benjamin Schoolland
 * @version 1.0
 */
public class InventoryManager {

    /** The list of salable products available in the store inventory. */
    private List<SalableProduct> inventory;

    /**
     * Constructs a new InventoryManager and initializes the inventory.
     * Should be invoked when the StoreFront starts up.
     */
    public InventoryManager() {
        inventory = new ArrayList<>();
        initializeInventory();
    }

    /**
     * Initializes the store inventory with the initial set of products.
     * Includes 2 weapons, 2 armor pieces, and 2 health items.
     * This method is invoked when the StoreFront starts up.
     */
    private void initializeInventory() {
        // Weapons
        inventory.add(new Weapon("Flame Sword",
                "A blazing sword forged in dragon fire",
                150.00, 5, 35));
        inventory.add(new Weapon("Shadow Dagger",
                "A swift dagger that strikes from the darkness",
                85.00, 8, 20));

        // Armor
        inventory.add(new Armor("Iron Shield",
                "A sturdy shield made of tempered iron",
                120.00, 4, 30));
        inventory.add(new Armor("Dragon Scale Chestplate",
                "Legendary armor crafted from dragon scales",
                250.00, 3, 50));

        // Health
        inventory.add(new Health("Healing Potion",
                "A crimson potion that restores vitality",
                25.00, 15, 50));
        inventory.add(new Health("Elixir of Life",
                "A rare elixir that fully restores health",
                75.00, 5, 100));
    }

    /**
     * Removes a salable product from the store inventory by decreasing its quantity.
     * This method should be invoked when a salable product is purchased.
     *
     * @param product the product to remove from inventory
     * @return {@code true} if the product was successfully removed, {@code false} if out of stock
     */
    public boolean removeProduct(SalableProduct product) {
        if (product == null || product.getQuantity() <= 0) {
            return false;
        }
        product.setQuantity(product.getQuantity() - 1);
        return true;
    }

    /**
     * Adds a salable product to the store inventory by increasing its quantity.
     * This method should be invoked when a salable product purchase is canceled.
     *
     * @param product the product to add back to inventory
     * @return {@code true} if the product was successfully added
     */
    public boolean addProduct(SalableProduct product) {
        if (product == null) {
            return false;
        }
        product.setQuantity(product.getQuantity() + 1);
        return true;
    }

    /**
     * Returns the entire inventory of salable products.
     *
     * @return the list of all salable products in inventory
     */
    public List<SalableProduct> getInventory() {
        return inventory;
    }

    /**
     * Returns the number of products in the inventory.
     *
     * @return the inventory size
     */
    public int getInventorySize() {
        return inventory.size();
    }

    /**
     * Returns the product at the specified index.
     *
     * @param index the zero-based index of the product
     * @return the {@link SalableProduct} at the given index, or {@code null} if invalid
     */
    public SalableProduct getProduct(int index) {
        if (index < 0 || index >= inventory.size()) {
            return null;
        }
        return inventory.get(index);
    }
}
