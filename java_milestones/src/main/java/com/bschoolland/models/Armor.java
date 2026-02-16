package com.bschoolland.models;

/**
 * Represents an armor product that can be sold in the store.
 * Extends SalableProduct with protection multiplier and weight properties.
 */
public class Armor extends SalableProduct {
    private int protectionMultiplier;
    private double weight;

    /**
     * Constructor for Armor.
     * @param id The unique identifier for the product.
     * @param name The name of the armor.
     * @param description The description of the armor.
     * @param price The price of the armor.
     * @param protectionMultiplier The protection multiplier of the armor.
     * @param weight The weight of the armor.
     */
    public Armor(int id, String name, String description, double price, int protectionMultiplier, double weight) {
        super(id, name, description, price);
        this.protectionMultiplier = protectionMultiplier;
        this.weight = weight;
    }

    public int getProtectionMultiplier() {
        return protectionMultiplier;
    }

    public void setProtectionMultiplier(int protectionMultiplier) {
        this.protectionMultiplier = protectionMultiplier;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    @Override
    public String getProductType() {
        return "Armor";
    }

    @Override
    public String toString() {
        return super.toString() + ", Protection: " + protectionMultiplier + ", Weight: " + weight;
    }
}
