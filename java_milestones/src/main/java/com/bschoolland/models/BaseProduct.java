package com.bschoolland.models;

/**
 * Abstract base class for all products in the store.
 * Contains common properties: id, name, description, and price.
 */
public abstract class BaseProduct {
    private int id;
    private String name;
    private String description;
    private double price;

    /**
     * Constructor for BaseProduct.
     * @param id The unique identifier for the product.
     * @param name The name of the product.
     * @param description The description of the product.
     * @param price The price of the product.
     */
    public BaseProduct(int id, String name, String description, double price) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Name: " + name + ", Description: " + description + ", Price: $" + String.format("%.2f", price);
    }
}
