
package com.plantry.service;

import com.plantry.model.Meal;
import com.plantry.model.MealPlan;
import com.plantry.model.PlannedMeal;
import com.plantry.repository.MealPlanRepository;
import com.plantry.repository.MealRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/*
 * [Demo 3]
 * Manages a user's meal plans and scheduled meals.
 * Supports creating plans, adding meals, and removing meals.
 */
@Service
public class MealPlanService {

    private final MealPlanRepository mealPlanRepository;
    private final MealRepository mealRepository;

    public MealPlanService(MealPlanRepository mealPlanRepository,
                           MealRepository mealRepository) {
        this.mealPlanRepository = mealPlanRepository;
        this.mealRepository = mealRepository;
    }

    // Creates a new meal plan.
    public MealPlan createMealPlan(String userId, MealPlan mealPlan) {

        validateMealPlan(mealPlan);

        mealPlan.setId(null);
        mealPlan.setUserId(userId);

        return mealPlanRepository.save(mealPlan);
    }

    // Retrieves all meal plans belonging to a user.
    public List<MealPlan> getMealPlansByUser(String userId) {
        return mealPlanRepository.findByUserId(userId);
    }

    // Retrieves one meal plan after checking ownership.
    public MealPlan getMealPlanById(String userId, String mealPlanId) {

        MealPlan mealPlan = mealPlanRepository.findById(mealPlanId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Meal plan not found."));

        verifyOwnership(userId, mealPlan);

        return mealPlan;
    }

    // Adds an existing meal to a meal plan.
    public MealPlan addPlannedMeal(String userId, String mealPlanId,
                                   PlannedMeal plannedMeal) {

        MealPlan mealPlan = getMealPlanById(userId, mealPlanId);

        validatePlannedMeal(plannedMeal);

        // Verify that the selected meal belongs to the current user.
        Meal meal = mealRepository.findById(plannedMeal.getMealId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Meal not found."));

        if (!userId.equals(meal.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this meal.");
        }

        // Ensure the scheduled date is within the plan's date range.
        LocalDate scheduledDate = LocalDate.parse(plannedMeal.getDate());
        LocalDate startDate = LocalDate.parse(mealPlan.getStartDate());
        LocalDate endDate = LocalDate.parse(mealPlan.getEndDate());

        if (scheduledDate.isBefore(startDate)
                || scheduledDate.isAfter(endDate)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Scheduled date must be within the meal plan date range.");
        }

        // Prevent duplicate meals in the same date and slot.
        boolean slotOccupied = mealPlan.getPlannedMeals().stream()
                .anyMatch(existing ->
                        existing.getDate().equals(plannedMeal.getDate())
                                && existing.getMealSlot().equalsIgnoreCase(
                                plannedMeal.getMealSlot()));

        if (slotOccupied) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This meal slot is already occupied.");
        }

        mealPlan.getPlannedMeals().add(plannedMeal);

        return mealPlanRepository.save(mealPlan);
    }

    // Removes a scheduled meal from a meal plan.
    public MealPlan removePlannedMeal(String userId, String mealPlanId,
                                      String mealId, String date,
                                      String mealSlot) {

        MealPlan mealPlan = getMealPlanById(userId, mealPlanId);

        boolean removed = mealPlan.getPlannedMeals().removeIf(
                plannedMeal ->
                        plannedMeal.getMealId().equals(mealId)
                                && plannedMeal.getDate().equals(date)
                                && plannedMeal.getMealSlot()
                                .equalsIgnoreCase(mealSlot));

        if (!removed) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Scheduled meal not found.");
        }

        return mealPlanRepository.save(mealPlan);
    }

    private void validateMealPlan(MealPlan mealPlan) {

        if (mealPlan == null
                || mealPlan.getName() == null
                || mealPlan.getName().isBlank()
                || mealPlan.getStartDate() == null
                || mealPlan.getEndDate() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Meal plan name, start date, and end date are required.");
        }

        try {
            LocalDate start = LocalDate.parse(mealPlan.getStartDate());
            LocalDate end = LocalDate.parse(mealPlan.getEndDate());

            if (end.isBefore(start)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "End date cannot be before start date.");
            }
        } catch (java.time.format.DateTimeParseException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Dates must use YYYY-MM-DD format.");
        }
    }

    private void validatePlannedMeal(PlannedMeal plannedMeal) {

        if (plannedMeal == null
                || plannedMeal.getMealId() == null
                || plannedMeal.getMealId().isBlank()
                || plannedMeal.getDate() == null
                || plannedMeal.getMealSlot() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Meal ID, date, and meal slot are required.");
        }

        try {
            LocalDate.parse(plannedMeal.getDate());
        } catch (java.time.format.DateTimeParseException exception) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Date must use YYYY-MM-DD format.");
        }

        List<String> validSlots = List.of(
                "Breakfast", "Lunch", "Dinner", "Snack");

        boolean validSlot = validSlots.stream()
                .anyMatch(slot ->
                        slot.equalsIgnoreCase(plannedMeal.getMealSlot()));

        if (!validSlot) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Meal slot must be Breakfast, Lunch, Dinner, or Snack.");
        }

        plannedMeal.setMealSlot(
                validSlots.stream()
                        .filter(slot -> slot.equalsIgnoreCase(
                                plannedMeal.getMealSlot()))
                        .findFirst()
                        .orElse(plannedMeal.getMealSlot()));
    }

    private void verifyOwnership(String userId, MealPlan mealPlan) {

        if (!userId.equals(mealPlan.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You do not have access to this meal plan.");
        }
    }
}
