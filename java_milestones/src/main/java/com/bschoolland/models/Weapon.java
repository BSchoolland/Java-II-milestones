package com.bschoolland.models;

/**
 * Represents a weapon product that can be sold in the store.
 * Extends SalableProduct with a damage property.
 */
public class Weapon extends SalableProduct {
    private int damage;

    /**
     * Constructor for Weapon.
     * @param id The unique identifier for the product.
     * @param name The name of the weapon.
     * @param description The description of the weapon.
     * @param price The price of the weapon.
     * @param damage The damage value of the weapon.
     */
    public Weapon(int id, String name, String description, double price, int damage) {
        super(id, name, description, price);
        this.damage = damage;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    @Override
    public String getProductType() {
        return "Weapon";
    }

    @Override
    public String toString() {
        return super.toString() + ", Damage: " + damage;
    }
}
