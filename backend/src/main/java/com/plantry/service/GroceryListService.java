package com.plantry.service;

import com.plantry.model.GroceryItem;
import com.plantry.model.GroceryList;
import com.plantry.model.Ingredient;
import com.plantry.model.Meal;
import com.plantry.model.MealIngredient;
import com.plantry.model.MealPlan;
import com.plantry.model.PantryItem;
import com.plantry.model.PlannedMeal;
import com.plantry.repository.GroceryListRepository;
import com.plantry.repository.IngredientRepository;
import com.plantry.repository.MealPlanRepository;
import com.plantry.repository.MealRepository;
import com.plantry.repository.PantryItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * [Demo 3 and 4] Manages grocery lists and per-user pantry inventory.
 * Aggregates all scheduled ingredients before subtracting available stock.
 * Generating a list does not change the user's actual pantry quantities.
 */
@Service
public class GroceryListService {
    private final GroceryListRepository groceryListRepository;
    private final MealPlanRepository mealPlanRepository;
    private final MealRepository mealRepository;
    private final PantryItemRepository pantryItemRepository;
    private final IngredientRepository ingredientRepository;

    /**
     * Injects persistence dependencies for shopping lists and pantry operations.
     * @param groceryListRepository grocery list storage
     * @param mealPlanRepository meal schedule storage
     * @param mealRepository saved meal storage
     * @param pantryItemRepository pantry inventory storage
     * @param ingredientRepository ingredient catalogue storage
     */
    public GroceryListService(GroceryListRepository groceryListRepository,
                              MealPlanRepository mealPlanRepository,
                              MealRepository mealRepository,
                              PantryItemRepository pantryItemRepository,
                              IngredientRepository ingredientRepository) {
        this.groceryListRepository = groceryListRepository;
        this.mealPlanRepository = mealPlanRepository;
        this.mealRepository = mealRepository;
        this.pantryItemRepository = pantryItemRepository;
        this.ingredientRepository = ingredientRepository;
    }

    /**
     * Generates a shopping list for a meal plan after accounting for pantry stock.
     * @param userId authenticated user's identifier
     * @param mealPlanId selected meal plan identifier
     * @return newly saved grocery list
     * @throws ResponseStatusException if a required record is absent, invalid or not owned by the user
     */
    public GroceryList generateGroceryList(String userId, String mealPlanId) {
        MealPlan plan = mealPlanRepository.findById(mealPlanId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Meal plan not found."));
        if (!userId.equals(plan.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have access to this meal plan.");
        }

        // Keep insertion order for a predictable checklist; cache repeated meals.
        Map<String, GroceryItem> aggregatedIngredients = new LinkedHashMap<>();
        Map<String, Meal> mealCache = new HashMap<>();
        for (PlannedMeal plannedMeal : plan.getPlannedMeals()) {
            String mealId = plannedMeal.getMealId();
            if (mealId == null || mealId.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Meal plan contains an invalid meal identifier.");
            }
            Meal meal = mealCache.computeIfAbsent(mealId, id ->
                    mealRepository.findById(id).orElseThrow(() ->
                            new ResponseStatusException(HttpStatus.NOT_FOUND,
                                    "Scheduled meal not found.")));
            if (!userId.equals(meal.getUserId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "You do not have access to this meal.");
            }
            // Each scheduled entry contributes one full saved recipe.
            for (MealIngredient ingredient : meal.getIngredients()) {
                aggregateIngredient(aggregatedIngredients, ingredient);
            }
        }

        // Demo 4: subtract stock only once, after combining all requirements.
        List<GroceryItem> items = subtractPantryInventory(userId, aggregatedIngredients);
        return groceryListRepository.save(new GroceryList(userId, mealPlanId, items));
    }

    /**
     * Adds one meal ingredient to the total required quantity for its ID.
     * @param totals map of combined grocery requirements
     * @param ingredient ingredient and quantity from a saved recipe
     */
    private void aggregateIngredient(Map<String, GroceryItem> totals,
                                     MealIngredient ingredient) {
        String id = ingredient.getIngredientId();
        double quantity = ingredient.getQuantityGrams();
        if (id == null || id.isBlank() || !Double.isFinite(quantity) || quantity <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Meal contains invalid ingredient data.");
        }
        GroceryItem existing = totals.get(id);
        if (existing == null) {
            totals.put(id, new GroceryItem(id, ingredient.getIngredientName(), quantity));
        } else {
            // Decimal arithmetic reduces common binary floating-point artifacts.
            double combined = BigDecimal.valueOf(existing.getQuantityGrams())
                    .add(BigDecimal.valueOf(quantity)).doubleValue();
            if (!Double.isFinite(combined)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Combined ingredient quantity is too large.");
            }
            existing.setQuantityGrams(combined);
        }
    }

    /**
     * Retrieves the authenticated user's current inventory.
     * @param userId authenticated user's identifier
     * @return list of available pantry ingredients
     */
    public List<PantryItem> getPantryInventory(String userId) {
        return pantryItemRepository.findByUserId(userId);
    }

    /**
     * Creates or replaces the stock quantity of an ingredient, rather than incrementing it.
     * @param userId authenticated user's identifier
     * @param ingredientId catalogue ingredient identifier
     * @param quantityGrams total available stock in grams
     * @return saved inventory record
     * @throws ResponseStatusException if the ingredient or quantity is invalid
     */
    public PantryItem updatePantryItem(String userId, String ingredientId, Double quantityGrams) {
        if (ingredientId == null || ingredientId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "An ingredient identifier is required.");
        }
        if (quantityGrams == null || !Double.isFinite(quantityGrams) || quantityGrams < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Pantry quantity must be a finite, non-negative number.");
        }
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Ingredient not found."));
        // The deterministic ID makes repeated PUT requests replace the same record.
        return pantryItemRepository.save(new PantryItem(userId, ingredientId,
                ingredient.getName(), quantityGrams));
    }

    /**
     * Removes one ingredient from the authenticated user's pantry.
     * @param userId authenticated user's identifier
     * @param ingredientId ingredient to remove
     */
    public void removePantryItem(String userId, String ingredientId) {
        String id = PantryItem.generateId(userId, ingredientId);
        PantryItem item = pantryItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Pantry item not found."));
        if (!userId.equals(item.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have access to this pantry item.");
        }
        pantryItemRepository.delete(item);
    }

    /**
     * Subtracts each pantry quantity from the combined recipe requirement.
     * Ingredients already fully stocked are omitted. No inventory writes occur.
     * @param userId authenticated user's identifier
     * @param totals combined ingredient requirements
     * @return ingredients still requiring purchase, initially unchecked
     */
    private List<GroceryItem> subtractPantryInventory(String userId,
                                                      Map<String, GroceryItem> totals) {
        Map<String, Double> availableStock = new HashMap<>();
        // One database lookup for the user's entire pantry.
        for (PantryItem item : pantryItemRepository.findByUserId(userId)) {
            double available = item.getQuantityGrams();
            if (!Double.isFinite(available) || available < 0) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Invalid pantry inventory quantity.");
            }
            availableStock.put(item.getIngredientId(), available);
        }
        List<GroceryItem> adjustedItems = new ArrayList<>();
        for (GroceryItem required : totals.values()) {
            double available = availableStock.getOrDefault(required.getIngredientId(), 0.0);
            // Clamp the result to zero; never create a negative shopping quantity.
            BigDecimal remaining = BigDecimal.valueOf(required.getQuantityGrams())
                    .subtract(BigDecimal.valueOf(available)).max(BigDecimal.ZERO);
            if (remaining.signum() > 0) {
                adjustedItems.add(new GroceryItem(required.getIngredientId(),
                        required.getIngredientName(), remaining.doubleValue()));
            }
        }
        return adjustedItems;
    }

    /**
     * @param userId authenticated user
     * @return user's saved grocery lists
     */
    public List<GroceryList> getGroceryListsByUser(String userId) {
        return groceryListRepository.findByUserId(userId);
    }

    /**
     * @param userId authenticated user
     * @param mealPlanId selected meal plan
     * @return matching grocery lists belonging to the user
     */
    public List<GroceryList> getGroceryListsByMealPlan(String userId, String mealPlanId) {
        return groceryListRepository.findByUserIdAndMealPlanId(userId, mealPlanId);
    }

    /**
     * Retrieves a grocery list and checks its ownership.
     * @param userId authenticated user
     * @param groceryListId requested list identifier
     * @return owned grocery list
     */
    public GroceryList getGroceryListById(String userId, String groceryListId) {
        GroceryList list = groceryListRepository.findById(groceryListId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Grocery list not found."));
        if (!userId.equals(list.getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You do not have access to this grocery list.");
        }
        return list;
    }

    /**
     * Reverses the selected item's purchase status without changing pantry stock.
     * @param userId authenticated user
     * @param groceryListId selected grocery list
     * @param ingredientId selected grocery item
     * @return updated grocery list
     */
    public GroceryList togglePurchased(String userId, String groceryListId, String ingredientId) {
        GroceryList list = getGroceryListById(userId, groceryListId);
        for (GroceryItem item : list.getItems()) {
            if (ingredientId.equals(item.getIngredientId())) {
                item.setPurchased(!item.isPurchased());
                return groceryListRepository.save(list);
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Grocery item not found.");
    }

    /**
     * Deletes an owned grocery list without deleting meals, plans or inventory.
     * @param userId authenticated user
     * @param groceryListId list identifier
     */
    public void deleteGroceryList(String userId, String groceryListId) {
        groceryListRepository.delete(getGroceryListById(userId, groceryListId));
    }
}
