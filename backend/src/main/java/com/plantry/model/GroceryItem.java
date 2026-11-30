
package com.plantry.model;

/**
 * Represents an individual ingredient within a grocery list.
 * Stores the combined quantity required across planned meals
 * and whether the ingredient has been purchased.
 */
public class GroceryItem {

    private String ingredientId;
    private String ingredientName;
    private double quantityGrams;
    private boolean purchased;

    // Default constructor
    public GroceryItem() {
    }

    // Constructor for a newly generated grocery item
    public GroceryItem(String ingredientId, String ingredientName,
                       double quantityGrams) {
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.quantityGrams = quantityGrams;
        this.purchased = false;
    }

    // Full constructor
    public GroceryItem(String ingredientId, String ingredientName,
                       double quantityGrams, boolean purchased) {
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.quantityGrams = quantityGrams;
        this.purchased = purchased;
    }

    public String getIngredientId() {
        return ingredientId;
    }

    public void setIngredientId(String ingredientId) {
        this.ingredientId = ingredientId;
    }

    public String getIngredientName() {
        return ingredientName;
    }

    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    public double getQuantityGrams() {
        return quantityGrams;
    }

    public void setQuantityGrams(double quantityGrams) {
        this.quantityGrams = quantityGrams;
    }

    public boolean isPurchased() {
        return purchased;
    }

    public void setPurchased(boolean purchased) {
        this.purchased = purchased;
    }
}
