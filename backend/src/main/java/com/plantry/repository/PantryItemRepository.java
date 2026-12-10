
package com.plantry.repository;

import com.plantry.model.PantryItem;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * [Demo 4]
 * Repository responsible for storing and retrieving pantry
 * inventory documents from MongoDB.
 */
@Repository
public interface PantryItemRepository
        extends MongoRepository<PantryItem, String> {

    /**
     * Retrieves all pantry items belonging to a specific user.
     *
     * @param userId identifier of the pantry owner
     * @return pantry inventory belonging to the specified user
     */
    List<PantryItem> findByUserId(String userId);
}
