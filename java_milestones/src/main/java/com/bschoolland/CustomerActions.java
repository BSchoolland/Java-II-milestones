package com.bschoolland;

import java.util.List;

import com.bschoolland.models.ProductWithQuantity;
import com.bschoolland.services.InventoryManager;
import com.bschoolland.services.StoreFront;
import com.bschoolland.util.InputUtilities;

/**
 * This class handles the customer actions for the store front application.
 * It provides a menu for the customer to view products, search for products, add products to cart, remove products from cart, view cart, and checkout.
 * It also provides a method to handle the customer actions.
 */
public class CustomerActions {
    // store front instance to access the store front functionality
    private StoreFront store;
    // input utilities instance to handle the user input
    private InputUtilities inputUtilities;

    /**
     * Constructor for the CustomerActions class.
     * @param store The store front instance to access the store front functionality.
     */
    public CustomerActions(StoreFront store) {
        this.store = store;
        this.inputUtilities = new InputUtilities();
    }

    /**
     * Method to handle the customer actions.
     * It provides a menu for the customer to view products, search for products, add products to cart, remove products from cart, view cart, and checkout.
     */
    public void handleCustomerActions() {
        boolean exitRequested = false;
        while (!exitRequested) {
            System.out.println("\n========================================");
            System.out.println("You are using the app as a customer.");
            System.out.println("1. View Products");
            System.out.println("2. Search For a Product by Name or Description");
            System.out.println("3. Add Product to Cart");
            System.out.println("4. Remove Product from Cart");
            System.out.println("5. View Cart");
            System.out.println("6. Checkout");
            System.out.println("0. Exit");
            System.out.println("========================================");
            int choice = inputUtilities.readInt("Enter your choice: ", 0, 6);
            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    searchProducts();
                    break;
                case 3:
                    addToCart();
                    break;
                case 4:
                    removeFromCart();
                    break;
                case 5:
                    viewCart();
                    break;
                case 6:
                    checkout();
                    break;
                case 0:
                    exitRequested = true;
                    break;
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Displays all available products for purchase.
     */
    private void viewProducts() {
        System.out.println("\n--- Available Products ---");
        InventoryManager inventory = store.getInventoryManager();
        List<ProductWithQuantity> products = inventory.getAllProducts();
        
        if (products.isEmpty()) {
            System.out.println("No products available.");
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
     * Adds a product to the cart.
     * Placeholder for Milestone 3.
     */
    private void addToCart() {
        System.out.println("\n--- Add Product to Cart ---");
        System.out.println("Cart functionality not yet implemented (Milestone 3).");
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Removes a product from the cart.
     * Placeholder for Milestone 3.
     */
    private void removeFromCart() {
        System.out.println("\n--- Remove Product from Cart ---");
        System.out.println("Cart functionality not yet implemented (Milestone 3).");
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Displays the contents of the cart.
     * Placeholder for Milestone 3.
     */
    private void viewCart() {
        System.out.println("\n--- Your Cart ---");
        System.out.println("Cart functionality not yet implemented (Milestone 3).");
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }

    /**
     * Processes checkout.
     * Placeholder for Milestone 3.
     */
    private void checkout() {
        System.out.println("\n--- Checkout ---");
        System.out.println("Checkout functionality not yet implemented (Milestone 3).");
        System.out.println("Press Enter to continue...");
        inputUtilities.waitForEnter();
    }
}
