package com.bschoolland;

import com.bschoolland.models.SalableProduct;
import com.bschoolland.util.InputUtilities;
import com.bschoolland.services.FileService;
import com.bschoolland.services.StoreFront;

import java.io.IOException;
import java.util.List;

/**
 * Handles the store manager actions for the store front application.
 * Provides a console menu with options for managing inventory,
 * including saving and loading inventory via the {@link FileService}.
 *
 * @author Benjamin Schoolland
 * @version 2.0
 */
public class StoreManagerActions {

    /** The store front instance providing inventory access. */
    private StoreFront store;

    /** The input utilities instance for reading user input. */
    private InputUtilities inputUtilities;

    /** The file service for saving and loading inventory. */
    private FileService fileService;

    /**
     * Constructs a new StoreManagerActions with a reference to the store front.
     *
     * @param store the {@link StoreFront} instance to access inventory
     */
    public StoreManagerActions(StoreFront store) {
        this.inputUtilities = new InputUtilities();
        this.store = store;
        this.fileService = new FileService();
    }

    /**
     * Runs the main store manager interaction loop.
     * Displays a menu of available management commands and processes
     * the manager's choice until they choose to exit.
     */
    public void handleManagerActions() {
        boolean exitRequested = false;
        while (!exitRequested) {
            System.out.println("\n--- Store Manager Menu ---");
            System.out.println("1. View Products");
            System.out.println("2. Search For a Product by Name or Description");
            System.out.println("3. Add Product to Inventory");
            System.out.println("4. Remove Product from Inventory");
            System.out.println("5. Update Product in Inventory");
            System.out.println("6. Save Inventory to File");
            System.out.println("7. Load Inventory from File");
            System.out.println("0. Exit");
            int choice = inputUtilities.readInt("Enter your choice: ", 0, 7);
            switch (choice) {
                case 1:
                    store.displayProducts();
                    break;
                case 2:
                    handleSearch();
                    break;
                case 3:
                    System.out.println("Add product functionality coming in a future milestone.");
                    break;
                case 4:
                    System.out.println("Remove product functionality coming in a future milestone.");
                    break;
                case 5:
                    System.out.println("Update product functionality coming in a future milestone.");
                    break;
                case 6:
                    handleSaveInventory();
                    break;
                case 7:
                    handleLoadInventory();
                    break;
                case 0:
                    exitRequested = true;
                    break;
            }
        }
        System.out.println("Goodbye, Manager!");
    }

    /**
     * Handles searching for products by name.
     * Prompts the manager for a search term and displays matching products.
     */
    private void handleSearch() {
        String term = inputUtilities.readString("Enter search term: ");
        List<SalableProduct> results = store.getInventoryManager().searchProductsByName(term);
        if (results.isEmpty()) {
            System.out.println("No products found matching '" + term + "'.");
        } else {
            System.out.println("\nSearch results for '" + term + "':");
            for (SalableProduct p : results) {
                System.out.println("  " + p.toString());
            }
        }
    }

    /**
     * Handles saving the current inventory to a JSON file.
     * Prompts the manager for a file path and writes the inventory data.
     */
    private void handleSaveInventory() {
        String filePath = inputUtilities.readString("Enter file path to save to (e.g. inventory.json): ");
        try {
            fileService.saveToFile(store.getInventory(), filePath);
            System.out.println("Inventory saved successfully to " + filePath);
        } catch (IOException e) {
            System.out.println("Error saving inventory: " + e.getMessage());
        }
    }

    /**
     * Handles loading inventory from a JSON file.
     * Prompts the manager for a file path and replaces the current inventory.
     */
    private void handleLoadInventory() {
        String filePath = inputUtilities.readString("Enter file path to load from (e.g. inventory.json): ");
        try {
            List<SalableProduct> products = fileService.loadFromFile(filePath);
            for (SalableProduct product : products) {
                store.getInventoryManager().addProduct(product);
            }
            System.out.println("Loaded " + products.size() + " product(s) from " + filePath);
        } catch (IOException e) {
            System.out.println("Error loading inventory: " + e.getMessage());
        }
    }
}
