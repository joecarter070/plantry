
package com.plantry.controller;

import com.plantry.model.MealPlan;
import com.plantry.model.PlannedMeal;
import com.plantry.service.MealPlanService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/*
 * [Demo 3]
 * REST controller for meal planning.
 * Provides endpoints to create plans, retrieve plans,
 * schedule meals, and remove scheduled meals.
 */
@RestController
@RequestMapping("/api/meal-plans")
public class MealPlanController {

    private final MealPlanService mealPlanService;

    public MealPlanController(MealPlanService mealPlanService) {
        this.mealPlanService = mealPlanService;
    }

    @PostMapping
    public ResponseEntity<MealPlan> createMealPlan(
            @RequestBody MealPlan mealPlan,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mealPlanService.createMealPlan(userId, mealPlan));
    }

    @GetMapping
    public ResponseEntity<List<MealPlan>> getMealPlans(HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealPlanService.getMealPlansByUser(userId));
    }

    @GetMapping("/{mealPlanId}")
    public ResponseEntity<MealPlan> getMealPlan(
            @PathVariable String mealPlanId,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealPlanService.getMealPlanById(userId, mealPlanId));
    }

    @PostMapping("/{mealPlanId}/meals")
    public ResponseEntity<MealPlan> addPlannedMeal(
            @PathVariable String mealPlanId,
            @RequestBody PlannedMeal plannedMeal,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealPlanService.addPlannedMeal(
                        userId, mealPlanId, plannedMeal));
    }

    @DeleteMapping("/{mealPlanId}/meals")
    public ResponseEntity<MealPlan> removePlannedMeal(
            @PathVariable String mealPlanId,
            @RequestParam String mealId,
            @RequestParam String date,
            @RequestParam String mealSlot,
            HttpSession session) {

        String userId = getAuthenticatedUserId(session);

        return ResponseEntity.ok(
                mealPlanService.removePlannedMeal(
                        userId, mealPlanId, mealId, date, mealSlot));
    }

    private String getAuthenticatedUserId(HttpSession session) {

        Object userId = session.getAttribute("userId");

        if (!(userId instanceof String)
                || ((String) userId).isBlank()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Please log in to access meal planning.");
        }

        return (String) userId;
    }
}
