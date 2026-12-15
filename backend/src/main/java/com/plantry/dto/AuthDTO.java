package com.plantry.dto;

/* [Demo 3]
This is the Data Transfer Object for user login and registration payloads, keeping sensitive fields like passwordHash out of API responses.
*/
public class AuthDTO {
    private String userId;
    private String name;
    private String email;
    private String password;
    private String token;
    private Long expiresAt;

    public AuthDTO(){}

    public String getUserId(){
        return userId;
    }
    public void setUserId(String userId){
        this.userId = userId;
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

    public String getPassword(){
        return password;
    }
    public void setPassword(String password){
        this.password = password;
    }

    public String getToken() {
        return token;
    }
    public void setToken(String token) {
        this.token = token;
    }
    public Long getExpiresAt() {
        return expiresAt;
    }
    public void setExpiresAt(Long expiresAt) {
        this.expiresAt = expiresAt; 
    }

}
