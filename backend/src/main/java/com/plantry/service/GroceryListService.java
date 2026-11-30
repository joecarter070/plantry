
package com.plantry.service;

import com.plantry.model.GroceryItem;
import com.plantry.model.GroceryList;
import com.plantry.model.Meal;
import com.plantry.model.MealIngredient;
import com.plantry.model.MealPlan;
import com.plantry.model.PlannedMeal;
import com.plantry.repository.GroceryListRepository;
import com.plantry.repository.MealRepository;
import com.plantry.repository.MealPlanRepository;

import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service responsible for generating and managing grocery lists.
 *
 * Grocery lists are generated from the meals scheduled within
 * a user's meal plan. Duplicate ingredients are combined by
 * summing their quantities in grams.
 *
 * This service also handles grocery list retrieval, purchase
 * status updates, ownership verification, and deletion.
 *
 * Pantry subtraction is deferred until Demo 4.
 */
@Service
public class GroceryListService {

    // Repository used to store and retrieve grocery lists.
    private final GroceryListRepository groceryListRepository;

    // Repository used to retrieve scheduled meal plans.
    private final MealPlanRepository mealPlanRepository;

    // Repository used to retrieve meals and their ingredients.
    private final MealRepository mealRepository;

    /**
     * Constructs the grocery list service and injects the
     * repositories required for database operations.
     *
     * @param groceryListRepository grocery list repository
     * @param mealPlanRepository meal plan repository
     * @param mealRepository meal repository
     */
    public GroceryListService(
            GroceryListRepository groceryListRepository,
            MealPlanRepository mealPlanRepository,
            MealRepository mealRepository) {

        this.groceryListRepository = groceryListRepository;
        this.mealPlanRepository = mealPlanRepository;
        this.mealRepository = mealRepository;
    }

    /**
     * Generates and saves a grocery list from a meal plan.
     *
     * Ingredients appearing in multiple scheduled meals are
     * combined into a single grocery item by summing their
     * quantities. Newly generated items are initially marked
     * as not purchased.
     *
     * @param userId identifier of the authenticated user
     * @param mealPlanId identifier of the selected meal plan
     * @return newly generated and saved grocery list
     * @throws ResponseStatusException if the meal plan or a
     *         referenced meal cannot be accessed
     */
    public GroceryList generateGroceryList(
            String userId, String mealPlanId) {

        // Retrieve the selected meal plan from MongoDB.
        MealPlan mealPlan = mealPlanRepository
                .findById(mealPlanId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Meal plan not found."));

        // Verify that the meal plan belongs to the current user.
        if (!userId.equals(mealPlan.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this meal plan.");
        }

        /*
         * Use ingredient IDs as map keys to prevent duplicate
         * grocery entries. LinkedHashMap preserves insertion
         * order when generating the final grocery list.
         */
        Map<String, GroceryItem> aggregatedIngredients =
                new LinkedHashMap<>();

        // Cache meals to avoid retrieving the same meal repeatedly.
        Map<String, Meal> mealCache = new LinkedHashMap<>();

        // Process every meal scheduled within the meal plan.
        for (PlannedMeal plannedMeal : mealPlan.getPlannedMeals()) {

            String mealId = plannedMeal.getMealId();

            // Retrieve the meal from the cache or database.
            Meal meal = mealCache.computeIfAbsent(
                    mealId,
                    id -> mealRepository.findById(id)
                            .orElseThrow(() ->
                                    new ResponseStatusException(
                                            HttpStatus.NOT_FOUND,
                                            "Scheduled meal not found: "
                                                    + id)));

            // Prevent access to meals belonging to another user.
            if (!userId.equals(meal.getUserId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "You do not have access to this meal.");
            }

            // Process each ingredient contained within the meal.
            for (MealIngredient ingredient : meal.getIngredients()) {
                aggregateIngredient(
                        aggregatedIngredients, ingredient);
            }
        }

        // Convert the aggregated map into a list of grocery items.
        List<GroceryItem> groceryItems =
                new ArrayList<>(aggregatedIngredients.values());

        // Create a grocery list associated with the user and plan.
        GroceryList groceryList = new GroceryList(
                userId,
                mealPlanId,
                groceryItems
        );

        // Save the generated grocery list to MongoDB.
        return groceryListRepository.save(groceryList);
    }

    /**
     * Adds an ingredient to the aggregated grocery list.
     *
     * If the ingredient already exists in the map, its quantity
     * is increased. Otherwise, a new grocery item is created.
     *
     * @param aggregatedIngredients map of aggregated grocery items
     * @param ingredient ingredient to add to the grocery list
     * @throws ResponseStatusException if ingredient data is invalid
     */
    private void aggregateIngredient(
            Map<String, GroceryItem> aggregatedIngredients,
            MealIngredient ingredient) {

        String ingredientId = ingredient.getIngredientId();
        double quantity = ingredient.getQuantityGrams();

        // Reject invalid ingredient identifiers or quantities.
        if (ingredientId == null || ingredientId.isBlank()
                || !Double.isFinite(quantity) || quantity <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Meal contains invalid ingredient data.");
        }

        // Check whether the ingredient has already been added.
        GroceryItem existingItem =
                aggregatedIngredients.get(ingredientId);

        if (existingItem != null) {

            // Combine the existing and additional quantities.
            double combinedQuantity =
                    existingItem.getQuantityGrams() + quantity;

            existingItem.setQuantityGrams(combinedQuantity);

        } else {

            // Create a new, initially unchecked grocery item.
            GroceryItem newItem = new GroceryItem(
                    ingredientId,
                    ingredient.getIngredientName(),
                    quantity
            );

            aggregatedIngredients.put(ingredientId, newItem);
        }
    }

    /**
     * Retrieves all grocery lists belonging to a specific user.
     *
     * @param userId identifier of the authenticated user
     * @return grocery lists belonging to the user
     */
    public List<GroceryList> getGroceryListsByUser(String userId) {

        return groceryListRepository.findByUserId(userId);
    }

    /**
     * Retrieves grocery lists associated with a specific meal
     * plan and belonging to the current user.
     *
     * @param userId identifier of the authenticated user
     * @param mealPlanId identifier of the meal plan
     * @return matching grocery lists
     */
    public List<GroceryList> getGroceryListsByMealPlan(
            String userId, String mealPlanId) {

        return groceryListRepository
                .findByUserIdAndMealPlanId(userId, mealPlanId);
    }

    /**
     * Retrieves an individual grocery list after verifying
     * that it belongs to the current user.
     *
     * @param userId identifier of the authenticated user
     * @param groceryListId identifier of the grocery list
     * @return requested grocery list
     * @throws ResponseStatusException if the grocery list does
     *         not exist or belongs to another user
     */
    public GroceryList getGroceryListById(
            String userId, String groceryListId) {

        // Retrieve the grocery list from MongoDB.
        GroceryList groceryList = groceryListRepository
                .findById(groceryListId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Grocery list not found."));

        // Verify that the current user owns the grocery list.
        if (!userId.equals(groceryList.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this grocery list.");
        }

        return groceryList;
    }

    /**
     * Toggles the purchase status of an individual grocery item.
     *
     * An unchecked item becomes checked, while a checked item
     * becomes unchecked. The updated grocery list is then
     * saved to MongoDB.
     *
     * @param userId identifier of the authenticated user
     * @param groceryListId identifier of the grocery list
     * @param ingredientId identifier of the grocery item
     * @return updated grocery list
     * @throws ResponseStatusException if the requested grocery
     *         item cannot be found
     */
    public GroceryList togglePurchased(
            String userId,
            String groceryListId,
            String ingredientId) {

        // Retrieve the grocery list and verify ownership.
        GroceryList groceryList =
                getGroceryListById(userId, groceryListId);

        // Locate the requested ingredient within the grocery list.
        for (GroceryItem item : groceryList.getItems()) {

            if (ingredientId.equals(item.getIngredientId())) {

                // Reverse the current purchase status.
                item.setPurchased(!item.isPurchased());

                // Persist the updated grocery list.
                return groceryListRepository.save(groceryList);
            }
        }

        // No matching ingredient was found in the grocery list.
        throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Grocery item not found.");
    }

    /**
     * Deletes an existing grocery list after verifying ownership.
     *
     * Deleting a grocery list does not delete the associated
     * meal plan, saved meals, or ingredients.
     *
     * @param userId identifier of the authenticated user
     * @param groceryListId identifier of the grocery list
     */
    public void deleteGroceryList(
            String userId, String groceryListId) {

        // Retrieve the grocery list and verify ownership.
        GroceryList groceryList =
                getGroceryListById(userId, groceryListId);

        // Remove the grocery list document from MongoDB.
        groceryListRepository.delete(groceryList);
    }
}
