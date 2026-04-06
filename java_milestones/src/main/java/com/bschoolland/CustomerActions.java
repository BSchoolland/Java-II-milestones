package com.bschoolland;

import com.bschoolland.models.SalableProduct;
import com.bschoolland.services.StoreFront;
import com.bschoolland.util.InputUtilities;

import java.util.Comparator;

/**
 * Handles the customer-facing actions for the Game Item Shop application.
 * Provides a console menu allowing the customer to view products,
 * purchase items, view cart, return items from cart, and checkout.
 * Interacts with the {@link StoreFront} to manage inventory and cart operations.
 * Features thematic shopkeeper dialogue for an immersive experience.
 *
 * @author Benjamin Schoolland
 * @version 2.0
 */
public class CustomerActions {

    /** The store front instance providing inventory and cart access. */
    private StoreFront store;

    /** The input utilities instance for reading user input. */
    private InputUtilities inputUtilities;

    /**
     * Constructs a new CustomerActions with a reference to the store front.
     *
     * @param store the {@link StoreFront} instance to access inventory and cart
     */
    public CustomerActions(StoreFront store) {
        this.store = store;
        this.inputUtilities = new InputUtilities();
    }

    /**
     * Runs the main customer interaction loop.
     * Displays a themed menu of available commands and processes the customer's
     * choice until they choose to exit. Provides shopkeeper feedback for each action.
     */
    public void handleCustomerActions() {
        boolean exitRequested = false;
        while (!exitRequested) {
            System.out.println();
            System.out.println("==========================================");
            System.out.println("        Game Item Shop - Customer Menu");
            System.out.println("==========================================");
            System.out.println("  1. Browse Wares      (View Products)");
            System.out.println("  2. Buy an Item       (Add to Cart)");
            System.out.println("  3. View Cart         (See Your Items)");
            System.out.println("  4. Return an Item    (Remove from Cart)");
            System.out.println("  5. Checkout          (Complete Purchase)");
            System.out.println("  6. Sort Products     (Sort Inventory)");
            System.out.println("  0. Leave the Shop    (Exit)");
            System.out.println("==========================================");
            int choice = inputUtilities.readInt("What would you like to do? ", 0, 6);
            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    purchaseProduct();
                    break;
                case 3:
                    viewCart();
                    break;
                case 4:
                    returnProduct();
                    break;
                case 5:
                    checkout();
                    break;
                case 6:
                    sortProducts();
                    break;
                case 0:
                    exitRequested = true;
                    break;
            }
        }
        System.out.println();
        System.out.println("\"Safe travels, adventurer! Come back");
        System.out.println(" anytime you need supplies!\"");
        System.out.println();
        System.out.println("You leave the Game Item Shop.");
    }

    /**
     * Displays all available products in the store inventory
     * with thematic shopkeeper dialogue.
     */
    private void viewProducts() {
        System.out.println();
        System.out.println("\"Take a look at my finest goods!\"");
        store.displayProducts();
    }

    /**
     * Displays the contents of the shopping cart
     * with thematic shopkeeper dialogue.
     */
    private void viewCart() {
        System.out.println();
        System.out.println("\"Let's see what you've picked out so far...\"");
        store.displayCart();
    }

    /**
     * Guides the customer through purchasing a product.
     * Displays the inventory, prompts for a product selection,
     * adds the product to the cart and removes from inventory.
     * Provides shopkeeper feedback on whether the purchase
     * succeeded or failed (e.g., if the item is out of stock).
     */
    private void purchaseProduct() {
        System.out.println();
        System.out.println("\"What catches your eye, adventurer?\"");
        store.displayProducts();
        int size = store.getInventorySize();
        if (size == 0) {
            System.out.println("\"Sorry, I'm all out of stock! Check back later.\"");
            return;
        }
        System.out.println("Enter 0 to cancel.");
        int choice = inputUtilities.readInt("Enter the item number to add to cart: ", 0, size);
        if (choice == 0) {
            System.out.println("\"Changed your mind? No worries, take your time!\"");
            return;
        }
        int index = choice - 1;
        SalableProduct product = store.getProduct(index);
        if (store.purchaseProduct(index)) {
            System.out.println();
            System.out.println("\"Excellent choice! The " + product.getName() + " is in your cart!\"");
            System.out.println("  Price: " + String.format("%.2f", product.getPrice()) + " gold.");
            System.out.println("  Remaining in stock: " + product.getQuantity());
        } else {
            System.out.println();
            System.out.println("\"Ah, sorry adventurer... I'm fresh out of " + product.getName() + "!\"");
            System.out.println("\"Check back later, I might get more in stock.\"");
        }
    }

    /**
     * Guides the customer through returning (cancelling) a product
     * from their shopping cart. Displays the cart, prompts for a product
     * selection, and moves the item back to inventory.
     * Includes thematic shopkeeper dialogue.
     */
    private void returnProduct() {
        System.out.println();
        System.out.println("\"Need to put something back? No problem!\"");
        store.displayCart();
        int size = store.getCartSize();
        if (size == 0) {
            System.out.println("\"Your cart is empty, nothing to return!\"");
            return;
        }
        System.out.println("Enter 0 to cancel.");
        int choice = inputUtilities.readInt("Enter the item number to remove from cart: ", 0, size);
        if (choice == 0) {
            System.out.println("\"Keeping it after all? Good choice!\"");
            return;
        }
        int index = choice - 1;
        SalableProduct product = store.getShoppingCart().getProduct(index);
        if (store.returnProduct(index)) {
            System.out.println();
            System.out.println("\"Got it! One " + product.getName() + " returned to the shelf.\"");
            System.out.println("  Updated stock: " + product.getQuantity());
        } else {
            System.out.println("\"Hmm, something went wrong with that return...\"");
        }
    }

    /**
     * Completes the customer's purchase by emptying the cart.
     * Displays the final cart contents and total before checkout.
     * Includes thematic shopkeeper dialogue.
     */
    private void checkout() {
        System.out.println();
        if (store.getCartSize() == 0) {
            System.out.println("\"You haven't picked anything yet! Browse around first.\"");
            return;
        }
        System.out.println("\"Ready to complete your purchase?\"");
        store.displayCart();
        System.out.println();
        System.out.println("Enter 1 to confirm purchase, or 0 to cancel.");
        int choice = inputUtilities.readInt("Confirm checkout? ", 0, 1);
        if (choice == 0) {
            System.out.println("\"Take your time, no rush!\"");
            return;
        }
        double total = store.getCartTotal();
        store.emptyCart();
        System.out.println();
        System.out.println("\"Pleasure doing business with you, adventurer!\"");
        System.out.println("  Total paid: " + String.format("%.2f", total) + " gold.");
        System.out.println("\"May your battles be victorious!\"");
    }

    /**
     * Allows the customer to sort the store inventory by name or price,
     * in ascending or descending order. Uses {@link Comparator} and
     * {@link Comparator#reversed()} from the Collections Framework.
     * Displays the sorted inventory after the sort is applied.
     */
    private void sortProducts() {
        System.out.println();
        System.out.println("\"Want me to rearrange the shelves? Sure thing!\"");
        System.out.println("  1. Sort by Name  (A-Z)");
        System.out.println("  2. Sort by Name  (Z-A)");
        System.out.println("  3. Sort by Price (Low to High)");
        System.out.println("  4. Sort by Price (High to Low)");
        System.out.println("  0. Cancel");
        int choice = inputUtilities.readInt("How would you like the products sorted? ", 0, 4);
        switch (choice) {
            case 1:
                store.sortInventory(SalableProduct.COMPARE_BY_NAME);
                System.out.println("\"Sorted by name, A to Z!\"");
                break;
            case 2:
                store.sortInventory(SalableProduct.COMPARE_BY_NAME.reversed());
                System.out.println("\"Sorted by name, Z to A!\"");
                break;
            case 3:
                store.sortInventory(SalableProduct.COMPARE_BY_PRICE);
                System.out.println("\"Sorted by price, cheapest first!\"");
                break;
            case 4:
                store.sortInventory(SalableProduct.COMPARE_BY_PRICE.reversed());
                System.out.println("\"Sorted by price, most expensive first!\"");
                break;
            case 0:
                System.out.println("\"No worries, I'll leave things as they are!\"");
                return;
        }
        store.displayProducts();
    }
}
