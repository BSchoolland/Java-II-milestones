package com.bschoolland.models;

/**
 * Represents a product that can be sold in the store.
 * Extends BaseProduct with additional functionality for salable items.
 */
public class SalableProduct extends BaseProduct {

    /**
     * Constructor for SalableProduct.
     * @param id The unique identifier for the product.
     * @param name The name of the product.
     * @param description The description of the product.
     * @param price The price of the product.
     */
    public SalableProduct(int id, String name, String description, double price) {
        super(id, name, description, price);
    }

    /**
     * Returns the type of product as a string.
     * Subclasses should override this method to return their specific type.
     * @return The type of product.
     */
    public String getProductType() {
        return "Generic";
    }

    @Override
    public String toString() {
        return "[" + getProductType() + "] " + super.toString();
    }
}
