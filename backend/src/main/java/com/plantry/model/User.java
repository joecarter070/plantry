package com.plantry.model;
/* [Demo 3]
    This is the MongoDB document for the "users" collection. It stores the basic
    account details for anyone registered in Plantry.
 */

import java.time.Instant;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document (collection = "users")
public class User {

    @Id 
    private String userId;
    private String name;
    private String email;
    private String passwordHash;
    private Instant createdAt = Instant.now();

    public User(){}

    public String getUserId(){
        return userId;
    }
    public void setUserId(String userId){
        this.userId =userId;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email = email;
    }

    public String getPasswordHash(){
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash){
        this.passwordHash = passwordHash;
    }

    public Instant getCreatedAt(){
        return createdAt;
    }
    public void setCreatedAt(Instant createdAt){
        this.createdAt = createdAt;
    }


}