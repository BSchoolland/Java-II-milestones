package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;

import java.util.Collections;
import java.util.List;

/**
 * Parses and executes administration commands against the {@link InventoryManager}.
 * Translates text-based commands into inventory operations and returns
 * JSON-formatted results via the {@link FileService}.
 * <p>
 * Supported commands:
 * <ul>
 *   <li><b>ALL</b> - Returns all products as JSON</li>
 *   <li><b>GET id</b> - Returns a single product by ID as JSON</li>
 *   <li><b>FIND name</b> - Returns matching products by name as JSON</li>
 *   <li><b>ADD json</b> - Adds products from JSON payload, returns updated inventory</li>
 *   <li><b>DELETE id</b> - Removes a product by ID, returns updated inventory</li>
 *   <li><b>SORT</b> - Sorts inventory ascending by name, returns sorted inventory</li>
 *   <li><b>SORTDESC</b> - Sorts inventory descending by name, returns sorted inventory</li>
 * </ul>
 *
 * @author Benjamin Schoolland
 * @version 1.0
 */
public class ParserService {

    /** The inventory manager to execute commands against. */
    private final InventoryManager inventoryManager;

    /** The file service for JSON serialization and persistence. */
    private final FileService fileService;

    /**
     * Constructs a new ParserService with the specified inventory manager
     * and file service.
     *
     * @param inventoryManager the {@link InventoryManager} to operate on
     * @param fileService      the {@link FileService} for JSON operations
     */
    public ParserService(InventoryManager inventoryManager, FileService fileService) {
        this.inventoryManager = inventoryManager;
        this.fileService = fileService;
    }

    /**
     * Parses a command string and executes the corresponding inventory operation.
     * Returns the result as a JSON string.
     *
     * @param commandLine the full command string (e.g., "GET 3", "ALL", "ADD [...]")
     * @return the JSON result of the command execution
     */
    public String parseCommand(String commandLine) {
        if (commandLine == null || commandLine.trim().isEmpty()) {
            return errorJson("No command received");
        }

        String trimmed = commandLine.trim();
        String command;
        String argument;

        int spaceIndex = trimmed.indexOf(' ');
        if (spaceIndex == -1) {
            command = trimmed.toUpperCase();
            argument = "";
        } else {
            command = trimmed.substring(0, spaceIndex).toUpperCase();
            argument = trimmed.substring(spaceIndex + 1).trim();
        }

        switch (command) {
            case "ALL":
                return handleAll();
            case "GET":
                return handleGet(argument);
            case "FIND":
                return handleFind(argument);
            case "ADD":
                return handleAdd(argument);
            case "DELETE":
                return handleDelete(argument);
            case "SORT":
                return handleSort();
            case "SORTDESC":
                return handleSortDesc();
            default:
                return errorJson("Unknown command: " + command);
        }
    }

    /**
     * Handles the ALL command by returning all products in inventory as JSON.
     *
     * @return JSON string of all products
     */
    private String handleAll() {
        List<SalableProduct> inventory = inventoryManager.getInventory();
        return fileService.toJson(inventory);
    }

    /**
     * Handles the GET command by finding a product by its ID.
     *
     * @param argument the product ID as a string
     * @return JSON string of the found product, or an error message
     */
    private String handleGet(String argument) {
        if (argument.isEmpty()) {
            return errorJson("GET requires a product ID");
        }
        try {
            int id = Integer.parseInt(argument);
            SalableProduct product = inventoryManager.findProductById(id);
            if (product == null) {
                return errorJson("Product not found with ID: " + id);
            }
            return fileService.toJson(List.of(product));
        } catch (NumberFormatException e) {
            return errorJson("Invalid ID format: " + argument);
        }
    }

    /**
     * Handles the FIND command by searching for products by name.
     *
     * @param argument the name search term
     * @return JSON string of matching products, or an error message
     */
    private String handleFind(String argument) {
        if (argument.isEmpty()) {
            return errorJson("FIND requires a product name");
        }
        List<SalableProduct> results = inventoryManager.searchProductsByName(argument);
        if (results.isEmpty()) {
            return errorJson("No products found matching: " + argument);
        }
        return fileService.toJson(results);
    }

    /**
     * Handles the ADD command by deserializing a JSON payload and adding
     * the products to inventory. Persists the updated inventory to file.
     *
     * @param argument the JSON string of products to add
     * @return JSON string of the updated full inventory
     */
    private String handleAdd(String argument) {
        if (argument.isEmpty()) {
            return errorJson("ADD requires a JSON payload");
        }
        try {
            List<SalableProduct> newProducts = fileService.fromJson(argument);
            for (SalableProduct product : newProducts) {
                inventoryManager.addProduct(product);
            }
            persistInventory();
            return fileService.toJson(inventoryManager.getInventory());
        } catch (Exception e) {
            return errorJson("Failed to parse JSON: " + e.getMessage());
        }
    }

    /**
     * Handles the DELETE command by removing a product by its ID.
     * Persists the updated inventory to file.
     *
     * @param argument the product ID as a string
     * @return JSON string of the updated full inventory
     */
    private String handleDelete(String argument) {
        if (argument.isEmpty()) {
            return errorJson("DELETE requires a product ID");
        }
        try {
            int id = Integer.parseInt(argument);
            boolean removed = inventoryManager.removeProduct(id);
            if (!removed) {
                return errorJson("Product not found with ID: " + id);
            }
            persistInventory();
            return fileService.toJson(inventoryManager.getInventory());
        } catch (NumberFormatException e) {
            return errorJson("Invalid ID format: " + argument);
        }
    }

    /**
     * Handles the SORT command by sorting inventory ascending by name.
     *
     * @return JSON string of the sorted inventory
     */
    private String handleSort() {
        inventoryManager.sortInventory(SalableProduct.COMPARE_BY_NAME);
        return fileService.toJson(inventoryManager.getInventory());
    }

    /**
     * Handles the SORTDESC command by sorting inventory descending by name.
     *
     * @return JSON string of the sorted inventory in descending order
     */
    private String handleSortDesc() {
        inventoryManager.sortInventory(Collections.reverseOrder(SalableProduct.COMPARE_BY_NAME));
        return fileService.toJson(inventoryManager.getInventory());
    }

    /**
     * Persists the current inventory to the default JSON file.
     * Errors are logged to stderr but do not interrupt command processing.
     */
    private void persistInventory() {
        try {
            fileService.saveToFile(inventoryManager.getInventory());
        } catch (Exception e) {
            System.err.println("Warning: Could not persist inventory to file: " + e.getMessage());
        }
    }

    /**
     * Creates a JSON-formatted error message string.
     *
     * @param message the error description
     * @return a JSON string containing the error message
     */
    private String errorJson(String message) {
        return "{\"error\": \"" + message.replace("\"", "\\\"") + "\"}";
    }
}
