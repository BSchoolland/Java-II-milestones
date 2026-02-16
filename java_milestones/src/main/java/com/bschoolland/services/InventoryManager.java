package com.bschoolland.services;

import java.util.ArrayList;
import java.util.List;

import com.bschoolland.models.Armor;
import com.bschoolland.models.Health;
import com.bschoolland.models.ProductWithQuantity;
import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;

/**
 * Manages the inventory of SalableProducts available in the store.
 * Responsible for adding, finding, updating, removing, and sorting products in the inventory.
 */
public class InventoryManager {
    private List<ProductWithQuantity> inventoryList;
    private int nextId;

    /**
     * Constructor for InventoryManager.
     * @param shouldInitialize if true, initializes the inventory with some sample products
     */
    public InventoryManager(boolean shouldInitialize) {
        inventoryList = new ArrayList<>();
        nextId = 1;
        if (shouldInitialize) {
            initializeInventory();
        }
    }

    /**
     * Initialize the inventory with some sample products.
     */
    private void initializeInventory() {
        SalableProduct product1 = new Weapon(1, "Sword", "A sharp sword", 100, 10);
        SalableProduct product2 = new Weapon(2, "Axe", "A heavy axe", 150, 15);
        SalableProduct product3 = new Armor(3, "Shield", "A sturdy shield", 200, 3, 3);
        SalableProduct product4 = new Armor(4, "Helmet", "A shiny helmet", 50, 10, 1.5);

        inventoryList.add(new ProductWithQuantity(product1, 3));
        inventoryList.add(new ProductWithQuantity(product2, 3));
        inventoryList.add(new ProductWithQuantity(product3, 9));
        inventoryList.add(new ProductWithQuantity(product4, 4));

        // Health potion with ingredients
        List<String> potionIngredients = new ArrayList<>();
        potionIngredients.add("Water");
        potionIngredients.add("Herbs");
        potionIngredients.add("Magic");
        SalableProduct product5 = new Health(5, "Potion", "A healing potion", 20, 20, potionIngredients);
        inventoryList.add(new ProductWithQuantity(product5, 2));

        nextId = 6; // Next available ID
    }

    /**
     * Returns a list of all products in the inventory.
     * @return List of ProductWithQuantity objects.
     */
    public List<ProductWithQuantity> getAllProducts() {
        return new ArrayList<>(inventoryList);
    }

    /**
     * Returns the product with the matching ID.
     * @param id The ID of the product to find.
     * @return The ProductWithQuantity if found, null otherwise.
     */
    public ProductWithQuantity getProductById(int id) {
        for (ProductWithQuantity pwq : inventoryList) {
            if (pwq.getProduct().getId() == id) {
                return pwq;
            }
        }
        return null;
    }

    /**
     * Updates an existing product in the inventory.
     * @param product The product with updated properties.
     * @return true if the product was found and updated, false otherwise.
     */
    public boolean updateProduct(SalableProduct product) {
        for (ProductWithQuantity pwq : inventoryList) {
            if (pwq.getProduct().getId() == product.getId()) {
                pwq.setProduct(product);
                return true;
            }
        }
        return false;
    }

    /**
     * Searches for products by name (case-insensitive).
     * @param searchTerm The search term.
     * @return List of matching ProductWithQuantity objects.
     */
    public List<ProductWithQuantity> searchProductsByName(String searchTerm) {
        List<ProductWithQuantity> results = new ArrayList<>();
        for (ProductWithQuantity pwq : inventoryList) {
            if (pwq.getProduct().getName().toLowerCase().contains(searchTerm.toLowerCase())) {
                results.add(pwq);
            }
        }
        return results;
    }

    /**
     * Searches for products by description (case-insensitive).
     * @param searchTerm The search term.
     * @return List of matching ProductWithQuantity objects.
     */
    public List<ProductWithQuantity> searchProductsByDescription(String searchTerm) {
        List<ProductWithQuantity> results = new ArrayList<>();
        for (ProductWithQuantity pwq : inventoryList) {
            if (pwq.getProduct().getDescription().toLowerCase().contains(searchTerm.toLowerCase())) {
                results.add(pwq);
            }
        }
        return results;
    }

    /**
     * Removes a product from the inventory.
     * @param product The product to remove.
     * @return true if the product was found and removed, false otherwise.
     */
    public boolean removeProduct(SalableProduct product) {
        return inventoryList.removeIf(pwq -> pwq.getProduct().getId() == product.getId());
    }

    /**
     * Removes a product from the inventory by ID.
     * @param productId The ID of the product to remove.
     * @return true if the product was found and removed, false otherwise.
     */
    public boolean removeProductById(int productId) {
        return inventoryList.removeIf(pwq -> pwq.getProduct().getId() == productId);
    }

    /**
     * Adds a new product to the inventory.
     * @param product The product to add.
     * @param quantity The initial quantity.
     */
    public void addProduct(SalableProduct product, int quantity) {
        inventoryList.add(new ProductWithQuantity(product, quantity));
    }

    /**
     * Clears all items from the inventory.
     */
    public void clearInventory() {
        inventoryList.clear();
        nextId = 1;
    }

    /**
     * Generates the next unique product ID.
     * @return The next available ID.
     */
    public int getNextId() {
        return nextId++;
    }

    /**
     * Gets the current count of products in inventory.
     * @return The number of distinct products.
     */
    public int getProductCount() {
        return inventoryList.size();
    }

    // Sorting methods - placeholders for later implementation

    /**
     * Sorts products by name.
     * Placeholder for Milestone implementation.
     */
    public void sortProductsByName() {
        // TODO: Implement in later milestone
    }

    /**
     * Sorts products by price.
     * Placeholder for Milestone implementation.
     */
    public void sortProductsByPrice() {
        // TODO: Implement in later milestone
    }

    /**
     * Sorts products by date.
     * Placeholder for Milestone implementation.
     */
    public void sortProductsByDate() {
        // TODO: Implement in later milestone
    }
}
