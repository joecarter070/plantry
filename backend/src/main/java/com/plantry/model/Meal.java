
package com.plantry.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/*
 * [Demo 3]
 * Represents a recipe created by a user.
 * Stores its ingredients, serving count, and calculated
 * nutritional totals.
 */
@Document(collection = "meals")
public class Meal {

    @Id
    private String id;

    private String userId;
    private String name;
    private int servings;

    private List<MealIngredient> ingredients = new ArrayList<>();

    private double totalCalories;
    private double totalProtein;
    private double totalCarbs;
    private double totalFat;

    // Default constructor for MongoDB mapping.
    public Meal() {
    }

    public Meal(String userId, String name, int servings,
                List<MealIngredient> ingredients) {
        this.userId = userId;
        this.name = name;
        this.servings = servings;
        setIngredients(ingredients);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getServings() {
        return servings;
    }

    public void setServings(int servings) {
        this.servings = servings;
    }

    public List<MealIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<MealIngredient> ingredients) {
        this.ingredients = ingredients != null
                ? new ArrayList<>(ingredients)
                : new ArrayList<>();
    }

    public double getTotalCalories() {
        return totalCalories;
    }

    public void setTotalCalories(double totalCalories) {
        this.totalCalories = totalCalories;
    }

    public double getTotalProtein() {
        return totalProtein;
    }

    public void setTotalProtein(double totalProtein) {
        this.totalProtein = totalProtein;
    }

    public double getTotalCarbs() {
        return totalCarbs;
    }

    public void setTotalCarbs(double totalCarbs) {
        this.totalCarbs = totalCarbs;
    }

    public double getTotalFat() {
        return totalFat;
    }

    public void setTotalFat(double totalFat) {
        this.totalFat = totalFat;
    }
}
