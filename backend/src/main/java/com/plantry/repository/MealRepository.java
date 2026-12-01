
package com.plantry.repository;

import com.plantry.model.Meal;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/*
 * [Demo 3]
 * Repository for accessing the meals collection.
 * Supports CRUD operations and retrieving meals by user.
 */
@Repository
public interface MealRepository
        extends MongoRepository<Meal, String> {

    List<Meal> findByUserId(String userId);
}
