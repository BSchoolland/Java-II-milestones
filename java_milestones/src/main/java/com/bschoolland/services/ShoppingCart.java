package com.bschoolland.services;

import com.bschoolland.models.SalableProduct;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the shopping cart for the Game Item Shop.
 * Provides functionality to add products, remove products,
 * retrieve cart contents, and empty the cart.
 * This class is initialized when the StoreFront starts up.
 *
 * @author Benjamin Schoolland
 * @version 1.0
 */
public class ShoppingCart {

    /** The list of salable products in the shopping cart. */
    private List<SalableProduct> cartItems;

    /**
     * Constructs a new ShoppingCart and initializes it.
     * Should be invoked when the StoreFront starts up.
     */
    public ShoppingCart() {
        initializeCart();
    }

    /**
     * Initializes the shopping cart as an empty list.
     * This method is invoked when the StoreFront starts up.
     */
    private void initializeCart() {
        cartItems = new ArrayList<>();
    }

    /**
     * Adds a salable product to the shopping cart.
     * This method should be invoked when a salable product is purchased.
     *
     * @param product the product to add to the cart
     * @return {@code true} if the product was successfully added
     */
    public boolean addProduct(SalableProduct product) {
        if (product == null) {
            return false;
        }
        cartItems.add(product);
        return true;
    }

    /**
     * Removes a salable product from the shopping cart.
     * This method should be invoked when a salable product purchase is canceled.
     *
     * @param product the product to remove from the cart
     * @return {@code true} if the product was successfully removed, {@code false} if not found
     */
    public boolean removeProduct(SalableProduct product) {
        if (product == null) {
            return false;
        }
        return cartItems.remove(product);
    }

    /**
     * Returns the contents of the shopping cart.
     *
     * @return the list of all salable products in the cart
     */
    public List<SalableProduct> getContents() {
        return cartItems;
    }

    /**
     * Empties the contents of the shopping cart.
     * Removes all products from the cart.
     */
    public void emptyCart() {
        cartItems.clear();
    }

    /**
     * Returns the number of items in the shopping cart.
     *
     * @return the cart size
     */
    public int getCartSize() {
        return cartItems.size();
    }

    /**
     * Returns the product at the specified index in the cart.
     *
     * @param index the zero-based index of the product
     * @return the {@link SalableProduct} at the given index, or {@code null} if invalid
     */
    public SalableProduct getProduct(int index) {
        if (index < 0 || index >= cartItems.size()) {
            return null;
        }
        return cartItems.get(index);
    }

    /**
     * Calculates and returns the total price of all items in the cart.
     *
     * @return the total price of cart contents
     */
    public double getTotal() {
        double total = 0;
        for (SalableProduct product : cartItems) {
            total += product.getPrice();
        }
        return total;
    }

    /**
     * Checks if the shopping cart is empty.
     *
     * @return {@code true} if the cart is empty, {@code false} otherwise
     */
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
}
