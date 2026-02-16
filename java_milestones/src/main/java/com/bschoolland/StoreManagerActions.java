package com.bschoolland;

import java.util.ArrayList;
import java.util.List;

import com.bschoolland.models.Armor;
import com.bschoolland.models.Health;
import com.bschoolland.models.ProductWithQuantity;
import com.bschoolland.models.SalableProduct;
import com.bschoolland.models.Weapon;
import com.bschoolland.services.InventoryManager;
import com.bschoolland.services.StoreFront;
import com.bschoolland.util.InputUtilities;

/**
 * Handles the store manager actions for the store front application.
 * Provides menu options for managing inventory through the StoreFront.
 */
public class StoreManagerActions {
    private StoreFront store;
    private InputUtilities inputUtilities;

    /**
     * Constructor for StoreManagerActions.
     * @param store The store front instance to access inventory.
     */
    public StoreManagerActions(StoreFront store) {
        this.inputUtilities = new InputUtilities();
        this.store = store;
    }

    /**
     * Main method to handle manager actions.
     * Displays menu and routes to appropriate action handlers.
     */
    public void handleManagerActions() {
        boolean exitRequested = false;
        while (!exitRequested) {
            System.out.println("\n========================================");
            System.out.println("You are using the app as a store manager.");
            System.out.println("What would you like to do?");
            System.out.println("1. View Products");
            System.out.println("2. Search For a Product by Name or Description");
            System.out.println("3. Add Product to Inventory");
            System.out.println("4. Remove Product from Inventory");
            System.out.println("5. Update Product in Inventory");
            System.out.println("6. Save Inventory to File");
            System.out.println("7. Load Inventory from File");
            System.out.println("0. Exit");
            System.out.println("========================================");
            int choice = inputUtilities.readInt("Enter your choice: ", 0, 7);
            switch (choice) {
                case 1:
                    viewAllProducts();
                    break;
                case 2:
                    searchProducts();
                    break;
                case 3:
                    addProduct();
                    break;
                case 4:
                    removeProduct();
                    break;
                case 5:
                    updateProduct();
                    break;
                case 6:
                    saveInventory();
                    break;
                case 7:
                    loadInventory();
                    break;
                case 0:
                    exitRequested = true;
                    break;
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Displays all products in the inventory.
     */
    private void viewAllProducts() {
        System.out.println("\n--- All Products in Inventory ---");
        InventoryManager inventory = store.getInventoryManager();
        List<ProductWithQuantity> products = inventory.getAllProducts();
        
        if (products.isEmpty()) {
            System.out.println("No products in inventory.");
        } else {
            for (ProductWithQuantity pwq : products) {
                System.out.println(pwq);
            }
        }
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Searches for products by name or description.
     */
    private void searchProducts() {
        System.out.println("\n--- Search Products ---");
        System.out.println("1. Search by Name");
        System.out.println("2. Search by Description");
        int searchChoice = inputUtilities.readInt("Enter your choice: ", 1, 2);
        
        String searchTerm = inputUtilities.readString("Enter search term:");
        
        InventoryManager inventory = store.getInventoryManager();
        List<ProductWithQuantity> results;
        
        if (searchChoice == 1) {
            results = inventory.searchProductsByName(searchTerm);
        } else {
            results = inventory.searchProductsByDescription(searchTerm);
        }
        
        if (results.isEmpty()) {
            System.out.println("No products found matching '" + searchTerm + "'");
        } else {
            System.out.println("\n--- Search Results ---");
            for (ProductWithQuantity pwq : results) {
                System.out.println(pwq);
            }
        }
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Adds a new product to the inventory.
     * Generates a unique ID for the new product.
     */
    private void addProduct() {
        System.out.println("\n--- Add New Product ---");
        System.out.println("Select product type:");
        System.out.println("1. Weapon");
        System.out.println("2. Armor");
        System.out.println("3. Health Potion");
        int typeChoice = inputUtilities.readInt("Enter your choice: ", 1, 3);
        
        InventoryManager inventory = store.getInventoryManager();
        int newId = inventory.getNextId();
        
        // Get common product properties
        String name = inputUtilities.readString("Enter product name:");
        String description = inputUtilities.readString("Enter product description:");
        double price = inputUtilities.readDouble("Enter price:");
        int quantity = inputUtilities.readInt("Enter quantity:");
        
        SalableProduct newProduct = null;
        
        switch (typeChoice) {
            case 1: // Weapon
                int damage = inputUtilities.readInt("Enter damage value:");
                newProduct = new Weapon(newId, name, description, price, damage);
                break;
            case 2: // Armor
                int protection = inputUtilities.readInt("Enter protection multiplier:");
                double weight = inputUtilities.readDouble("Enter weight:");
                newProduct = new Armor(newId, name, description, price, protection, weight);
                break;
            case 3: // Health
                int healthPoints = inputUtilities.readInt("Enter health points:");
                String ingredientsInput = inputUtilities.readString("Enter ingredients (comma-separated):");
                List<String> ingredients = new ArrayList<>();
                for (String ingredient : ingredientsInput.split(",")) {
                    ingredients.add(ingredient.trim());
                }
                newProduct = new Health(newId, name, description, price, healthPoints, ingredients);
                break;
        }
        
        if (newProduct != null) {
            inventory.addProduct(newProduct, quantity);
            System.out.println("Product added successfully with ID: " + newId);
        }
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Removes a product from the inventory.
     */
    private void removeProduct() {
        System.out.println("\n--- Remove Product ---");
        viewAllProductsSimple();
        
        int productId = inputUtilities.readInt("Enter the ID of the product to remove (0 to cancel):");
        if (productId == 0) {
            return;
        }
        
        InventoryManager inventory = store.getInventoryManager();
        ProductWithQuantity pwq = inventory.getProductById(productId);
        
        if (pwq == null) {
            System.out.println("Product not found with ID: " + productId);
        } else {
            System.out.println("Are you sure you want to remove: " + pwq.getProduct().getName() + "?");
            boolean confirm = inputUtilities.readBoolean("Confirm removal");
            if (confirm) {
                inventory.removeProductById(productId);
                System.out.println("Product removed successfully.");
            } else {
                System.out.println("Removal cancelled.");
            }
        }
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Updates an existing product in the inventory.
     * Uses instanceof to handle subclass-specific properties.
     */
    private void updateProduct() {
        System.out.println("\n--- Update Product ---");
        viewAllProductsSimple();
        
        int productId = inputUtilities.readInt("Enter the ID of the product to update (0 to cancel):");
        if (productId == 0) {
            return;
        }
        
        InventoryManager inventory = store.getInventoryManager();
        ProductWithQuantity pwq = inventory.getProductById(productId);
        
        if (pwq == null) {
            System.out.println("Product not found with ID: " + productId);
            System.out.println("Press Enter to continue...");
            inputUtilities.waitForEnter();
            return;
        }
        
        SalableProduct product = pwq.getProduct();
        System.out.println("Current product: " + product);
        
        // Update common properties
        String newName = inputUtilities.readString("Current name: " + product.getName() + ". Enter new name (or press Enter to keep current):");
        if (!newName.isEmpty()) {
            product.setName(newName);
        }
        
        String newDescription = inputUtilities.readString("Current description: " + product.getDescription() + ". Enter new description (or press Enter to keep current):");
        if (!newDescription.isEmpty()) {
            product.setDescription(newDescription);
        }
        
        int newPrice = inputUtilities.readInt("Current price is $" + product.getPrice() + ". Enter new price (or -1 to keep current):");
        if (newPrice >= 0) {
            product.setPrice(newPrice);
        }
        
        // Update quantity
        int newQuantity = inputUtilities.readInt("Current quantity is " + pwq.getQuantity() + ". Enter new quantity (or -1 to keep current):");
        if (newQuantity >= 0) {
            pwq.setQuantity(newQuantity);
        }
        
        // Handle subclass-specific properties using instanceof
        if (product instanceof Weapon) {
            Weapon weapon = (Weapon) product;
            int newDamage = inputUtilities.readInt("Current damage is " + weapon.getDamage() + ". Enter new damage value (or -1 to keep current):");
            if (newDamage >= 0) {
                weapon.setDamage(newDamage);
            }
        } else if (product instanceof Armor) {
            Armor armor = (Armor) product;
            int newProtection = inputUtilities.readInt("Current protection is " + armor.getProtectionMultiplier() + ". Enter new protection (or -1 to keep current):");
            if (newProtection >= 0) {
                armor.setProtectionMultiplier(newProtection);
            }
            int newWeight = inputUtilities.readInt("Current weight is " + armor.getWeight() + ". Enter new weight (or -1 to keep current):");
            if (newWeight >= 0) {
                armor.setWeight(newWeight);
            }
        } else if (product instanceof Health) {
            Health health = (Health) product;
            int newHealthPoints = inputUtilities.readInt("Current health points is " + health.getHealthPoints() + ". Enter new health points (or -1 to keep current):");
            if (newHealthPoints >= 0) {
                health.setHealthPoints(newHealthPoints);
            }
            String ingredientsInput = inputUtilities.readString("Current ingredients: " + health.getIngredients() + ". Enter new ingredients (comma-separated, or press Enter to keep current):");
            if (!ingredientsInput.isEmpty()) {
                List<String> ingredients = new ArrayList<>();
                for (String ingredient : ingredientsInput.split(",")) {
                    ingredients.add(ingredient.trim());
                }
                health.setIngredients(ingredients);
            }
        }
        
        System.out.println("Product updated successfully.");
        System.out.println("Updated product: " + product);
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Saves inventory to file.
     * Placeholder for Milestone 4.
     */
    private void saveInventory() {
        System.out.println("\n--- Save Inventory to File ---");
        String filename = inputUtilities.readString("Enter filename:");
        
        boolean success = store.saveInventoryToFile(filename);
        if (success) {
            System.out.println("Inventory saved successfully to " + filename);
        } else {
            System.out.println("Save functionality not yet implemented (Milestone 4).");
        }
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Loads inventory from file.
     * Placeholder for Milestone 4.
     */
    private void loadInventory() {
        System.out.println("\n--- Load Inventory from File ---");
        String filename = inputUtilities.readString("Enter filename:");
        
        boolean success = store.loadInventoryFromFile(filename);
        if (success) {
            System.out.println("Inventory loaded successfully from " + filename);
        } else {
            System.out.println("Load functionality not yet implemented (Milestone 4).");
        }
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Helper method to display all products in a simple format.
     */
    private void viewAllProductsSimple() {
        InventoryManager inventory = store.getInventoryManager();
        List<ProductWithQuantity> products = inventory.getAllProducts();
        
        if (products.isEmpty()) {
            System.out.println("No products in inventory.");
        } else {
            System.out.println("Available products:");
            for (ProductWithQuantity pwq : products) {
                System.out.println("  " + pwq);
            }
        }
    }
}
