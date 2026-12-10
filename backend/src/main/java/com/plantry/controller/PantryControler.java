package com.plantry.controller;

import com.plantry.model.PantryItem;
import com.plantry.service.GroceryListService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

/** [Demo 4] Exposes authenticated pantry inventory endpoints. */
@RestController
@RequestMapping("/api/pantry")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class PantryController {
    private final GroceryListService groceryListService;

    /** @param groceryListService service that manages pantry inventory */
    public PantryController(GroceryListService groceryListService) {
        this.groceryListService = groceryListService;
    }

    /**
     * GET /api/pantry
     * @param session server-side authenticated session
     * @return current user's inventory
     */
    @GetMapping
    public ResponseEntity<List<PantryItem>> getPantryInventory(HttpSession session) {
        return ResponseEntity.ok(groceryListService.getPantryInventory(getAuthenticatedUserId(session)));
    }

    /**
     * PUT /api/pantry/{ingredientId}
     * @param ingredientId catalogue identifier
     * @param request replacement stock quantity
     * @param session server-side authenticated session
     * @return saved pantry item
     */
    @PutMapping("/{ingredientId}")
    public ResponseEntity<PantryItem> updatePantryItem(
            @PathVariable("ingredientId") String ingredientId,
            @RequestBody PantryQuantityRequest request, HttpSession session) {
        return ResponseEntity.ok(groceryListService.updatePantryItem(
                getAuthenticatedUserId(session), ingredientId, request.quantityGrams()));
    }

    /**
     * DELETE /api/pantry/{ingredientId}
     * @param ingredientId catalogue identifier
     * @param session server-side authenticated session
     * @return HTTP 204 on successful removal
     */
    @DeleteMapping("/{ingredientId}")
    public ResponseEntity<Void> removePantryItem(
            @PathVariable("ingredientId") String ingredientId, HttpSession session) {
        groceryListService.removePantryItem(getAuthenticatedUserId(session), ingredientId);
        return ResponseEntity.noContent().build();
    }

    /** @param quantityGrams total available stock; null is rejected by the service */
    public record PantryQuantityRequest(Double quantityGrams) { }

    /**
     * Resolves the authenticated identity without accepting a client-supplied user ID.
     * @param session server-side HTTP session
     * @return authenticated user's identifier
     */
    private String getAuthenticatedUserId(HttpSession session) {
        Object userId = session.getAttribute("userId");
        if (!(userId instanceof String id) || id.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please log in to manage your pantry.");
        }
        return id;
    }
}
