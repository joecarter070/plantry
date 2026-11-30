
package com.plantry.repository;

import com.plantry.model.GroceryList;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface responsible for managing grocery list
 * documents within the MongoDB grocery_lists collection.
 *
 * Extends MongoRepository to provide standard CRUD operations
 * and custom queries for retrieving grocery lists by user
 * and meal plan identifiers.
 */
@Repository
public interface GroceryListRepository
        extends MongoRepository<GroceryList, String> {

    /**
     * Retrieves all grocery lists belonging to a specific user.
     *
     * @param userId unique identifier of the user
     * @return list of grocery lists belonging to the user,
     *         or an empty list if none are found
     */
    List<GroceryList> findByUserId(String userId);

    /**
     * Retrieves all grocery lists generated from a specific
     * meal plan.
     *
     * @param mealPlanId unique identifier of the meal plan
     * @return list of grocery lists associated with the meal plan,
     *         or an empty list if none are found
     */
    List<GroceryList> findByMealPlanId(String mealPlanId);

    /**
     * Retrieves grocery lists belonging to a specific user
     * and associated with a specific meal plan.
     *
     * Allows the service layer to retrieve grocery lists
     * while restricting results to the specified owner.
     *
     * @param userId unique identifier of the user
     * @param mealPlanId unique identifier of the meal plan
     * @return matching grocery lists, or an empty list if
     *         no matching documents are found
     */
    List<GroceryList> findByUserIdAndMealPlanId(
            String userId, String mealPlanId);

}
