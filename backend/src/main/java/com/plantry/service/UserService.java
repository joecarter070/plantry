package com.plantry.service;

import com.plantry.dto.AuthDTO;
import com.plantry.model.User;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.plantry.repository.UserRepository;

/* [Demo 3]
This service handles user registration, login verification, and basic profile lookup (full JWT security is deferred to Demo 4).
*/
@Service
public class UserService {
    private final UserRepository userRepository;
    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    public AuthDTO register(AuthDTO request){
        if (request.getEmail() == null || request.getPassword() == null || request.getName() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name, Email, and Password are requiered");
        }

        if (userRepository.findByEmail(request.getEmail().trim().toLowerCase()).isPresent()){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = new User();
        user.setName(request.getName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(request.getPassword());

        User saved = userRepository.save(user);
        return toSafeResponse(saved);
    }

    public AuthDTO login(AuthDTO request){
        if (request.getEmail() == null || request.getPassword() == null){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email and password are required.");
        }

        User user = userRepository.findByEmail(request.getEmail().trim().toLowerCase())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid email or password."));

        if (!user.getPasswordHash().equals(request.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "invalid email or password");
        }
        return toSafeResponse(user);
    }

    private AuthDTO toSafeResponse(User user){
        AuthDTO response = new AuthDTO();
        response.setUserId(user.getUserId());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        return response;
    }
}

