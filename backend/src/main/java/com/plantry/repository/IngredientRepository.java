
package com.plantry.repository;

import com.plantry.model.Ingredient;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/*
 * [Demo 3]
 * Repository for accessing the ingredients collection.
 * Supports standard CRUD operations and ingredient searches.
 */
@Repository
public interface IngredientRepository
        extends MongoRepository<Ingredient, String> {

    Optional<Ingredient> findByNameIgnoreCase(String name);

    List<Ingredient> findByNameContainingIgnoreCase(String name);
}
