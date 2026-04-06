package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;

import java.util.Comparator;
import java.util.List;

/**
 * Manages the store front for the Game Item Shop.
 * Integrates with {@link InventoryManager} for inventory operations
 * and {@link ShoppingCart} for cart operations.
 * Provides a unified interface for the application to interact with
 * both inventory and shopping cart functionality.
 *
 * @author Benjamin Schoolland
 * @version 2.0
 */
public class StoreFront {

    /** The inventory manager for managing store inventory. */
    private InventoryManager inventoryManager;

    /** The shopping cart for managing customer purchases. */
    private ShoppingCart shoppingCart;

    /**
     * Constructs a new StoreFront and initializes the inventory manager
     * and shopping cart. Both are initialized when the StoreFront starts up.
     */
    public StoreFront() {
        inventoryManager = new InventoryManager();
        shoppingCart = new ShoppingCart();
    }

    /**
     * Returns the inventory manager.
     *
     * @return the {@link InventoryManager} instance
     */
    public InventoryManager getInventoryManager() {
        return inventoryManager;
    }

    /**
     * Returns the shopping cart.
     *
     * @return the {@link ShoppingCart} instance
     */
    public ShoppingCart getShoppingCart() {
        return shoppingCart;
    }

    /**
     * Returns the list of all products currently in the store inventory.
     *
     * @return the list of salable products
     */
    public List<SalableProduct> getInventory() {
        return inventoryManager.getInventory();
    }

    /**
     * Displays all products in the store inventory to the console,
     * numbered for easy selection.
     */
    public void displayProducts() {
        List<SalableProduct> inventory = inventoryManager.getInventory();
        System.out.println("\n===== Game Item Shop - Inventory =====");
        System.out.printf("%-4s %-25s | %-45s | %13s | %s%n",
                "#", "Name", "Description", "Price", "Details");
        System.out.println("-".repeat(120));
        for (int i = 0; i < inventory.size(); i++) {
            System.out.printf("%-4d %s%n", (i + 1), inventory.get(i).toString());
        }
        System.out.println("=".repeat(120));
    }

    /**
     * Displays the contents of the shopping cart to the console.
     */
    public void displayCart() {
        List<SalableProduct> cartItems = shoppingCart.getContents();
        System.out.println("\n===== Shopping Cart =====");
        if (cartItems.isEmpty()) {
            System.out.println("Your cart is empty.");
        } else {
            System.out.printf("%-4s %-25s | %-45s | %13s%n",
                    "#", "Name", "Description", "Price");
            System.out.println("-".repeat(100));
            for (int i = 0; i < cartItems.size(); i++) {
                SalableProduct product = cartItems.get(i);
                System.out.printf("%-4d %-25s | %-45s | %8.2f gold%n",
                        (i + 1), product.getName(), product.getDescription(), product.getPrice());
            }
            System.out.println("-".repeat(100));
            System.out.printf("Total: %.2f gold%n", shoppingCart.getTotal());
        }
        System.out.println("=".repeat(100));
    }

    /**
     * Attempts to purchase a product by removing it from inventory
     * and adding it to the shopping cart.
     * Returns true if the purchase was successful, false if the product is
     * out of stock.
     *
     * @param index the zero-based index of the product in the inventory list
     * @return {@code true} if the purchase succeeded, {@code false} if out of stock
     */
    public boolean purchaseProduct(int index) {
        SalableProduct product = inventoryManager.getProduct(index);
        if (product == null) {
            return false;
        }
        if (product.getQuantity() > 0) {
            product.setQuantity(product.getQuantity() - 1);
            shoppingCart.addProduct(product);
            return true;
        }
        return false;
    }

    /**
     * Cancels a purchase (returns a product) by removing it from the cart
     * and adding it back to inventory.
     *
     * @param cartIndex the zero-based index of the product in the cart
     * @return {@code true} if the return succeeded, {@code false} if the index is invalid
     */
    public boolean returnProduct(int cartIndex) {
        SalableProduct product = shoppingCart.getProduct(cartIndex);
        if (product == null) {
            return false;
        }
        if (shoppingCart.removeProduct(product)) {
            product.setQuantity(product.getQuantity() + 1);
            return true;
        }
        return false;
    }

    /**
     * Returns the number of products in the store inventory.
     *
     * @return the inventory size
     */
    public int getInventorySize() {
        return inventoryManager.getInventorySize();
    }

    /**
     * Returns the product at the specified index in the inventory.
     *
     * @param index the zero-based index of the product
     * @return the {@link SalableProduct} at the given index, or {@code null} if invalid
     */
    public SalableProduct getProduct(int index) {
        return inventoryManager.getProduct(index);
    }

    /**
     * Returns the number of items in the shopping cart.
     *
     * @return the cart size
     */
    public int getCartSize() {
        return shoppingCart.getCartSize();
    }

    /**
     * Empties the shopping cart.
     */
    public void emptyCart() {
        shoppingCart.emptyCart();
    }

    /**
     * Returns the total price of all items in the cart.
     *
     * @return the cart total
     */
    public double getCartTotal() {
        return shoppingCart.getTotal();
    }

    /**
     * Sorts the store inventory using the specified comparator.
     * Delegates to {@link InventoryManager#sortInventory(Comparator)}.
     *
     * @param comparator the {@link Comparator} to determine the sort order
     */
    public void sortInventory(Comparator<SalableProduct> comparator) {
        inventoryManager.sortInventory(comparator);
    }
}
