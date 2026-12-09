
package com.plantry.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * [Demo 4]
 * Represents an ingredient currently available in a user's pantry.
 *
 * Pantry quantities are stored in grams to maintain consistency
 * with meal ingredients and grocery list quantities.
 */
@Document(collection = "pantry_items")
public class PantryItem {

    // Unique identifier for the user and ingredient combination.
    @Id
    private String id;

    // Identifier of the user who owns this pantry item.
    private String userId;

    // Identifier of the ingredient in the ingredient catalogue.
    private String ingredientId;

    // Display name of the ingredient.
    private String ingredientName;

    // Current quantity available in the user's pantry, in grams.
    private double quantityGrams;

    /**
     * Default constructor used by MongoDB object mapping.
     */
    public PantryItem() {
    }

    /**
     * Constructs a pantry inventory item.
     *
     * @param userId identifier of the pantry owner
     * @param ingredientId identifier of the ingredient
     * @param ingredientName display name of the ingredient
     * @param quantityGrams current available quantity in grams
     */
    public PantryItem(String userId,
                      String ingredientId,
                      String ingredientName,
                      double quantityGrams) {

        this.id = generateId(userId, ingredientId);
        this.userId = userId;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.quantityGrams = quantityGrams;
    }

    /**
     * Generates a deterministic identifier for a pantry item.
     *
     * Ensures each user has only one inventory record for
     * a particular ingredient. Encoding prevents separators
     * within identifiers from causing key collisions.
     *
     * @param userId identifier of the user
     * @param ingredientId identifier of the ingredient
     * @return unique pantry item identifier
     */
    public static String generateId(
            String userId, String ingredientId) {

        Base64.Encoder encoder =
                Base64.getUrlEncoder().withoutPadding();

        return encoder.encodeToString(
                userId.getBytes(StandardCharsets.UTF_8))
                + ":"
                + encoder.encodeToString(
                ingredientId.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * @return unique pantry item identifier
     */
    public String getId() {
        return id;
    }

    /**
     * @return identifier of the pantry owner
     */
    public String getUserId() {
        return userId;
    }

    /**
     * @return identifier of the associated ingredient
     */
    public String getIngredientId() {
        return ingredientId;
    }

    /**
     * @return display name of the ingredient
     */
    public String getIngredientName() {
        return ingredientName;
    }

    /**
     * @return available ingredient quantity in grams
     */
    public double getQuantityGrams() {
        return quantityGrams;
    }

    /**
     * Updates the available quantity of the ingredient.
     *
     * @param quantityGrams new available quantity in grams
     */
    public void setQuantityGrams(double quantityGrams) {
        this.quantityGrams = quantityGrams;
    }
}
