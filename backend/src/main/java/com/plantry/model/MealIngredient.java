
package com.plantry.model;

/*
 * [Demo 3]
 * Represents an ingredient and its quantity within a meal.
 * Nutritional information is calculated using the ingredient
 * catalogue's standardized values per 100 grams.
 */
public class MealIngredient {

    private String ingredientId;
    private String ingredientName;
    private double quantityGrams;

    // Default constructor for MongoDB mapping.
    public MealIngredient() {
    }

    public MealIngredient(String ingredientId, String ingredientName,
                          double quantityGrams) {
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.quantityGrams = quantityGrams;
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
}
