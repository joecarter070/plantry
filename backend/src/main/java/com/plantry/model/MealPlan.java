
package com.plantry.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/*
 * [Demo 3]
 * Represents a user's meal plan containing scheduled meals
 * across a calendar date range.
 */
@Document(collection = "meal_plans")
public class MealPlan {

    @Id
    private String id;

    private String userId;
    private String name;
    private String startDate;
    private String endDate;

    private List<PlannedMeal> plannedMeals = new ArrayList<>();

    // Default constructor for MongoDB mapping.
    public MealPlan() {
    }

    public MealPlan(String userId, String name,
                    String startDate, String endDate,
                    List<PlannedMeal> plannedMeals) {
        this.userId = userId;
        this.name = name;
        this.startDate = startDate;
        this.endDate = endDate;
        setPlannedMeals(plannedMeals);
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

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public List<PlannedMeal> getPlannedMeals() {
        return plannedMeals;
    }

    public void setPlannedMeals(List<PlannedMeal> plannedMeals) {
        this.plannedMeals = plannedMeals != null
                ? new ArrayList<>(plannedMeals)
                : new ArrayList<>();
    }
}
