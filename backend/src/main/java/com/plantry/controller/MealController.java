
package com.plantry.controller;

import com.plantry.model.Meal;
import com.plantry.service.MealService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * [Demo 3]
 * REST controller exposing endpoints for creating,
 * retrieving, updating, and deleting meals.
 */
@RestController
@RequestMapping("/api/meals")
public class MealController {

    private final MealService mealService;

    public MealController(MealService mealService) {
        this.mealService = mealService;
    }

    @PostMapping
    public ResponseEntity<Meal> createMeal(
            @RequestBody Meal meal,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mealService.createMeal(userId, meal));
    }

    @GetMapping
    public ResponseEntity<List<Meal>> getMeals(HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealService.getMealsByUser(userId));
    }

    @GetMapping("/{mealId}")
    public ResponseEntity<Meal> getMeal(
            @PathVariable String mealId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealService.getMealById(userId, mealId));
    }

    @PutMapping("/{mealId}")
    public ResponseEntity<Meal> updateMeal(
            @PathVariable String mealId,
            @RequestBody Meal meal,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealService.updateMeal(userId, mealId, meal));
    }

    @DeleteMapping("/{mealId}")
    public ResponseEntity<Void> deleteMeal(
            @PathVariable String mealId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        mealService.deleteMeal(userId, mealId);

        return ResponseEntity.noContent().build();
    }

    private String getAuthenticatedUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (!(userId instanceof String) || ((String) userId).isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "You must be logged in to manage meals.");
        }

        return (String) userId;
    }
}
