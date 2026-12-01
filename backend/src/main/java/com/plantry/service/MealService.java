
package com.plantry.service;

import com.plantry.model.Ingredient;
import com.plantry.model.Meal;
import com.plantry.model.MealIngredient;
import com.plantry.repository.IngredientRepository;
import com.plantry.repository.MealRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/*
 * [Demo 3]
 * Handles meal CRUD operations and calculates nutritional
 * totals using the ingredients and their gram quantities.
 */
@Service
public class MealService {

    private final MealRepository mealRepository;
    private final IngredientRepository ingredientRepository;

    public MealService(MealRepository mealRepository,
                       IngredientRepository ingredientRepository) {
        this.mealRepository = mealRepository;
        this.ingredientRepository = ingredientRepository;
    }

    // Creates a meal and calculates its nutritional totals.
    public Meal createMeal(String userId, Meal meal) {
        validateMeal(meal);
        meal.setId(null);
        meal.setUserId(userId);
        calculateNutrition(meal);
        return mealRepository.save(meal);
    }

    // Retrieves all meals belonging to a user.
    public List<Meal> getMealsByUser(String userId) {
        return mealRepository.findByUserId(userId);
    }

    // Retrieves one meal after checking ownership.
    public Meal getMealById(String userId, String mealId) {
        Meal meal = mealRepository.findById(mealId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Meal not found."));

        verifyOwnership(userId, meal);
        return meal;
    }

    // Updates an existing meal and recalculates nutrition.
    public Meal updateMeal(String userId, String mealId, Meal updatedMeal) {
        Meal existingMeal = getMealById(userId, mealId);

        validateMeal(updatedMeal);

        existingMeal.setName(updatedMeal.getName().trim());
        existingMeal.setServings(updatedMeal.getServings());
        existingMeal.setIngredients(updatedMeal.getIngredients());

        calculateNutrition(existingMeal);

        return mealRepository.save(existingMeal);
    }

    // Deletes a meal after checking ownership.
    public void deleteMeal(String userId, String mealId) {
        Meal meal = getMealById(userId, mealId);
        mealRepository.delete(meal);
    }

    // Validates required meal information.
    private void validateMeal(Meal meal) {
        if (meal == null
                || meal.getName() == null
                || meal.getName().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Meal name is required.");
        }

        if (meal.getServings() <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Servings must be greater than zero.");
        }

        if (meal.getIngredients() == null
                || meal.getIngredients().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one ingredient is required.");
        }
    }

    // Calculates total calories and macros for the entire recipe.
    private void calculateNutrition(Meal meal) {
        double calories = 0;
        double protein = 0;
        double carbs = 0;
        double fat = 0;

        for (MealIngredient mealIngredient : meal.getIngredients()) {

            if (mealIngredient.getIngredientId() == null
                    || mealIngredient.getIngredientId().isBlank()
                    || !Double.isFinite(mealIngredient.getQuantityGrams())
                    || mealIngredient.getQuantityGrams() <= 0) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Invalid ingredient or quantity.");
            }

            Ingredient ingredient = ingredientRepository
                    .findById(mealIngredient.getIngredientId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Ingredient not found."));

            mealIngredient.setIngredientName(ingredient.getName());

            double multiplier = mealIngredient.getQuantityGrams() / 100.0;

            calories += ingredient.getCaloriesPer100g() * multiplier;
            protein += ingredient.getProteinPer100g() * multiplier;
            carbs += ingredient.getCarbsPer100g() * multiplier;
            fat += ingredient.getFatPer100g() * multiplier;
        }

        meal.setTotalCalories(round(calories));
        meal.setTotalProtein(round(protein));
        meal.setTotalCarbs(round(carbs));
        meal.setTotalFat(round(fat));
    }

    // Rounds nutritional values to two decimal places.
    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    // Prevents users from accessing another user's meals.
    private void verifyOwnership(String userId, Meal meal) {
        if (!userId.equals(meal.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this meal.");
        }
    }
}
