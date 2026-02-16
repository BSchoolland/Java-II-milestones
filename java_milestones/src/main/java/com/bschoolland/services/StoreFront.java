package com.bschoolland.services;

/**
 * Represents the store front of the application.
 * Central management point with composition relationships.
 * Holds the InventoryManager and ShoppingCart and initializes the available products.
 */
public class StoreFront {

    private InventoryManager inventoryManager;
    // private ShoppingCart cart; // Implemented in Milestone 3

    /**
     * Constructor for the StoreFront class.
     * Initializes the inventory and cart.
     */
    public StoreFront() {
        // Initialize the inventory with sample products
        this.inventoryManager = new InventoryManager(true);
        // this.cart = new ShoppingCart(); // Implemented in Milestone 3
    }

    /**
     * Serialize the inventory to a file.
     * Implement this method in Milestone 4.
     * @param filename the name of the file to save the inventory to
     * @return true if the inventory was saved successfully, false otherwise
     */
    public boolean saveInventoryToFile(String filename) {
        // TODO: Implement this method in Milestone 4.
        return false;
    }

    /**
     * Load the inventory from a file.
     * Implement this method in Milestone 4.
     * @param filename the name of the file to load the inventory from
     * @return true if the inventory was loaded successfully, false otherwise
     */
    public boolean loadInventoryFromFile(String filename) {
        // TODO: Implement this method in Milestone 4.
        return false;
    }

    // Standard getters and setters

    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }

    public void setInventoryManager(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
    }

    /*
     * Uncomment when implementing Milestone 3
     * 
     * public ShoppingCart getCart() {
     *     return cart;
     * }
     * 
     * public void setCart(ShoppingCart cart) {
     *     this.cart = cart;
     * }
     */
}
