
package com.plantry.repository;

import com.plantry.model.MealPlan;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/*
 * [Demo 3]
 * Repository for accessing the meal_plans collection.
 * Supports CRUD operations and retrieving plans by user.
 */
@Repository
public interface MealPlanRepository
        extends MongoRepository<MealPlan, String> {

    List<MealPlan> findByUserId(String userId);
}
