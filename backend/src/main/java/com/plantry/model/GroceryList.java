
package com.plantry.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a grocery list generated from a user's meal plan.
 *
 * Each grocery list contains aggregated ingredients required
 * for the meals scheduled within the associated meal plan.
 * Grocery items are embedded directly within this MongoDB document.
 */
@Document(collection = "grocery_lists")
public class GroceryList {

    // Unique identifier for the grocery list in MongoDB.
    @Id
    private String id;

    // Identifier of the user who owns the grocery list.
    private String userId;

    // Identifier of the meal plan used to generate the list.
    private String mealPlanId;

    // Collection of aggregated ingredients and their purchase status.
    private List<GroceryItem> items = new ArrayList<>();

    /**
     * Default constructor required for object mapping
     * and JSON deserialization.
     */
    public GroceryList() {
    }

    /**
     * Constructs a grocery list for a specific user and meal plan.
     *
     * @param userId identifier of the user who owns the list
     * @param mealPlanId identifier of the associated meal plan
     * @param items aggregated grocery items
     */
    public GroceryList(String userId, String mealPlanId,
                       List<GroceryItem> items) {
        this.userId = userId;
        this.mealPlanId = mealPlanId;
        setItems(items);
    }

    /**
     * Returns the unique identifier of the grocery list.
     *
     * @return grocery list ID
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the unique identifier of the grocery list.
     *
     * @param id grocery list ID
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns the identifier of the user who owns the list.
     *
     * @return user ID
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Sets the owner of the grocery list.
     *
     * @param userId identifier of the user
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Returns the identifier of the associated meal plan.
     *
     * @return meal plan ID
     */
    public String getMealPlanId() {
        return mealPlanId;
    }

    /**
     * Associates the grocery list with a meal plan.
     *
     * @param mealPlanId identifier of the meal plan
     */
    public void setMealPlanId(String mealPlanId) {
        this.mealPlanId = mealPlanId;
    }

    /**
     * Returns all grocery items contained in the list.
     *
     * @return list of grocery items
     */
    public List<GroceryItem> getItems() {
        return items;
    }

    /**
     * Replaces the existing grocery items with a new collection.
     * Initializes an empty list if the supplied collection is null.
     *
     * @param items collection of grocery items
     */
    public void setItems(List<GroceryItem> items) {
        this.items = items != null
                ? new ArrayList<>(items)
                : new ArrayList<>();
    }
}
