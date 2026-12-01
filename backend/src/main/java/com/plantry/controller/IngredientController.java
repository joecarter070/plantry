
package com.plantry.controller;

import com.plantry.model.Ingredient;
import com.plantry.repository.IngredientRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/*
 * [Demo 3]
 * REST controller exposing /api/ingredients endpoints
 * for browsing, searching, and adding ingredients.
 */
@RestController
@RequestMapping("/api/ingredients")
public class IngredientController {

    private final IngredientRepository ingredientRepository;

    public IngredientController(IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    // Retrieve all ingredients in the catalogue.
    @GetMapping
    public ResponseEntity<List<Ingredient>> getIngredients(
            @RequestParam(required = false) String search) {

        List<Ingredient> ingredients;

        if (search != null && !search.isBlank()) {
            ingredients = ingredientRepository
                    .findByNameContainingIgnoreCase(search.trim());
        } else {
            ingredients = ingredientRepository.findAll();
        }

        return ResponseEntity.ok(ingredients);
    }

    // Add a new ingredient to the catalogue.
    @PostMapping
    public ResponseEntity<Ingredient> addIngredient(
            @RequestBody Ingredient ingredient,
            HttpSession session) {

        getAuthenticatedUserId(session);

        validateIngredient(ingredient);

        // Prevent duplicate ingredient names.
        if (ingredientRepository
                .findByNameIgnoreCase(ingredient.getName().trim())
                .isPresent()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This ingredient already exists.");
        }

        ingredient.setId(null);
        ingredient.setName(ingredient.getName().trim());

        Ingredient savedIngredient =
                ingredientRepository.save(ingredient);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedIngredient);
    }

    private void validateIngredient(Ingredient ingredient) {

        if (ingredient == null
                || ingredient.getName() == null
                || ingredient.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Ingredient name is required.");
        }

        if (!isValidNutrition(ingredient.getCaloriesPer100g())
                || !isValidNutrition(ingredient.getProteinPer100g())
                || !isValidNutrition(ingredient.getCarbsPer100g())
                || !isValidNutrition(ingredient.getFatPer100g())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Nutritional values must be valid non-negative numbers.");
        }
    }

    private boolean isValidNutrition(double value) {
        return Double.isFinite(value) && value >= 0;
    }

    private String getAuthenticatedUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (!(userId instanceof String)
                || ((String) userId).isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in to add ingredients.");
        }

        return (String) userId;
    }
}
