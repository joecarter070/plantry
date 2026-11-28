package com.plantry.repository;

import com.plantry.model.User;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

/* [Demo 3]
This is the Spring Data MongoDB repository interface for the "users" collection, handling user persistence and email lookups.
*/

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
}
