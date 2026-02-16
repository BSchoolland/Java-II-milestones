package com.bschoolland.models;

/**
 * Pairs a SalableProduct with a quantity count.
 * Used for both inventory items and cart items.
 */
public class ProductWithQuantity {
    private SalableProduct product;
    private int quantity;

    /**
     * Constructor for ProductWithQuantity.
     * @param product The SalableProduct.
     * @param quantity The quantity of the product.
     */
    public ProductWithQuantity(SalableProduct product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public SalableProduct getProduct() {
        return product;
    }

    public void setProduct(SalableProduct product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /**
     * Increases the quantity by the specified amount.
     * @param amount The amount to add.
     */
    public void addQuantity(int amount) {
        this.quantity += amount;
    }

    /**
     * Decreases the quantity by the specified amount.
     * @param amount The amount to subtract.
     * @return true if successful, false if would result in negative quantity.
     */
    public boolean removeQuantity(int amount) {
        if (this.quantity >= amount) {
            this.quantity -= amount;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return product.toString() + ", Quantity: " + quantity;
    }
}
