
package com.plantry.model;

/*
 * [Demo 3]
 * Represents one meal scheduled on a specific date
 * and meal slot within a user's meal plan.
 */
public class PlannedMeal {

    private String mealId;
    private String date;
    private String mealSlot;

    // Default constructor for MongoDB mapping.
    public PlannedMeal() {
    }

    public PlannedMeal(String mealId, String date, String mealSlot) {
        this.mealId = mealId;
        this.date = date;
        this.mealSlot = mealSlot;
    }

    public String getMealId() {
        return mealId;
    }

    public void setMealId(String mealId) {
        this.mealId = mealId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getMealSlot() {
        return mealSlot;
    }

    public void setMealSlot(String mealSlot) {
        this.mealSlot = mealSlot;
    }
}
