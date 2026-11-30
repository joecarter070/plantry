
package com.plantry.controller;

import com.plantry.model.GroceryList;
import com.plantry.service.GroceryListService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * REST controller responsible for handling HTTP requests
 * related to grocery list management.
 *
 * Provides endpoints for generating grocery lists from meal
 * plans, retrieving saved grocery lists, updating the purchase
 * status of individual grocery items, and deleting lists.
 *
 * All business logic and database operations are delegated
 * to GroceryListService.
 */
@RestController
@RequestMapping("/api/grocery-lists")
public class GroceryListController {

    // Service responsible for grocery list business logic.
    private final GroceryListService groceryListService;

    /**
     * Constructs the grocery list controller using
     * constructor-based dependency injection.
     *
     * @param groceryListService service responsible for
     *                           managing grocery lists
     */
    public GroceryListController(
            GroceryListService groceryListService) {

        this.groceryListService = groceryListService;
    }

    /**
     * Generates a new grocery list from a selected meal plan.
     *
     * Duplicate ingredients are combined by the service layer,
     * and the resulting grocery list is saved to MongoDB.
     *
     * Endpoint: POST /api/grocery-lists/generate/{mealPlanId}
     *
     * @param mealPlanId identifier of the selected meal plan
     * @param session current user's HTTP session
     * @return newly created grocery list with HTTP status 201
     */
    @PostMapping("/generate/{mealPlanId}")
    public ResponseEntity<GroceryList> generateGroceryList(
            @PathVariable("mealPlanId") String mealPlanId,
            HttpSession session) {

        // Retrieve the authenticated user's identifier.
        String userId = getAuthenticatedUserId(session);

        // Generate and persist the grocery list.
        GroceryList groceryList =
                groceryListService.generateGroceryList(
                        userId, mealPlanId);

        // Return the newly created resource.
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(groceryList);
    }

    /**
     * Retrieves all grocery lists belonging to the
     * authenticated user.
     *
     * If a meal plan identifier is supplied, only grocery
     * lists associated with that meal plan are returned.
     *
     * Endpoint: GET /api/grocery-lists
     * Endpoint: GET /api/grocery-lists?mealPlanId={mealPlanId}
     *
     * @param mealPlanId optional meal plan identifier
     * @param session current user's HTTP session
     * @return matching grocery lists with HTTP status 200
     */
    @GetMapping
    public ResponseEntity<List<GroceryList>> getGroceryLists(
            @RequestParam(
                    name = "mealPlanId",
                    required = false)
            String mealPlanId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        List<GroceryList> groceryLists;

        // Filter by meal plan when an identifier is provided.
        if (mealPlanId != null && !mealPlanId.isBlank()) {

            groceryLists =
                    groceryListService.getGroceryListsByMealPlan(
                            userId, mealPlanId);

        } else {

            // Retrieve all lists belonging to the user.
            groceryLists =
                    groceryListService.getGroceryListsByUser(
                            userId);
        }

        return ResponseEntity.ok(groceryLists);
    }

    /**
     * Retrieves a specific grocery list by its identifier.
     *
     * The service layer verifies that the requested grocery
     * list belongs to the authenticated user.
     *
     * Endpoint: GET /api/grocery-lists/{groceryListId}
     *
     * @param groceryListId identifier of the grocery list
     * @param session current user's HTTP session
     * @return requested grocery list with HTTP status 200
     */
    @GetMapping("/{groceryListId}")
    public ResponseEntity<GroceryList> getGroceryListById(
            @PathVariable("groceryListId") String groceryListId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        // Retrieve the requested list and verify ownership.
        GroceryList groceryList =
                groceryListService.getGroceryListById(
                        userId, groceryListId);

        return ResponseEntity.ok(groceryList);
    }

    /**
     * Toggles the purchase status of an individual grocery
     * item within an existing grocery list.
     *
     * Purchased items become unpurchased, and unpurchased
     * items become purchased. The updated grocery list is
     * persisted in MongoDB by the service layer.
     *
     * Endpoint:
     * PATCH /api/grocery-lists/{groceryListId}/items/{ingredientId}/toggle
     *
     * @param groceryListId identifier of the grocery list
     * @param ingredientId identifier of the selected ingredient
     * @param session current user's HTTP session
     * @return updated grocery list with HTTP status 200
     */
    @PatchMapping(
            "/{groceryListId}/items/{ingredientId}/toggle")
    public ResponseEntity<GroceryList> togglePurchased(
            @PathVariable("groceryListId") String groceryListId,
            @PathVariable("ingredientId") String ingredientId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        // Update the purchase status through the service.
        GroceryList updatedGroceryList =
                groceryListService.togglePurchased(
                        userId,
                        groceryListId,
                        ingredientId);

        return ResponseEntity.ok(updatedGroceryList);
    }

    /**
     * Deletes an existing grocery list.
     *
     * The service verifies ownership before deleting the
     * document. Associated meals, ingredients, and meal
     * plans are not affected.
     *
     * Endpoint: DELETE /api/grocery-lists/{groceryListId}
     *
     * @param groceryListId identifier of the grocery list
     * @param session current user's HTTP session
     * @return HTTP status 204 with no response body
     */
    @DeleteMapping("/{groceryListId}")
    public ResponseEntity<Void> deleteGroceryList(
            @PathVariable("groceryListId") String groceryListId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        // Delete the grocery list after verifying ownership.
        groceryListService.deleteGroceryList(
                userId, groceryListId);

        return ResponseEntity.noContent().build();
    }

    /**
     * Retrieves the authenticated user's identifier from
     * the server-side HTTP session.
     *
     * Using the session prevents clients from supplying
     * another user's identifier directly in a request.
     *
     * @param session current HTTP session
     * @return authenticated user's unique identifier
     * @throws ResponseStatusException if the user is
     *         not authenticated
     */
    private String getAuthenticatedUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        // Reject requests without a valid authenticated session.
        if (!(userId instanceof String)
                || ((String) userId).isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "You must be logged in to manage grocery lists.");
        }

        return (String) userId;
    }
}
