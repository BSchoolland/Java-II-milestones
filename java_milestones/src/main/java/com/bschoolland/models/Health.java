package com.bschoolland.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a health/potion product that can be sold in the store.
 * Extends SalableProduct with health points and ingredients properties.
 */
public class Health extends SalableProduct {
    private int healthPoints;
    private List<String> ingredients;

    /**
     * Constructor for Health.
     * @param id The unique identifier for the product.
     * @param name The name of the health item.
     * @param description The description of the health item.
     * @param price The price of the health item.
     * @param healthPoints The health points restored by the item.
     * @param ingredients The list of ingredients in the item.
     */
    public Health(int id, String name, String description, double price, int healthPoints, List<String> ingredients) {
        super(id, name, description, price);
        this.healthPoints = healthPoints;
        this.ingredients = new ArrayList<>(ingredients);
    }

    public int getHealthPoints() {
        return healthPoints;
    }

    public void setHealthPoints(int healthPoints) {
        this.healthPoints = healthPoints;
    }

    public List<String> getIngredients() {
        return new ArrayList<>(ingredients);
    }

    public void setIngredients(List<String> ingredients) {
        this.ingredients = new ArrayList<>(ingredients);
    }

    @Override
    public String getProductType() {
        return "Health";
    }

    @Override
    public String toString() {
        return super.toString() + ", Health Points: " + healthPoints + ", Ingredients: " + ingredients;
    }
}
