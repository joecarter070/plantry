
package com.plantry.controller;

import com.plantry.dto.AuthDTO;
import com.plantry.service.UserService;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
 * [Demo 3]
 * Handles user registration and login.
 * Stores the authenticated user's ID in the HTTP session
 * so protected features can identify the current user.
 */
@CrossOrigin(
        origins = "http://localhost:5173",
        allowCredentials = "true"
)
@RestController
@RequestMapping("api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDTO> register(
            @RequestBody AuthDTO request,
            HttpSession session) {

        AuthDTO user = userService.register(request);

        session.setAttribute("userId", user.getUserId());

        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDTO> login(
            @RequestBody AuthDTO request,
            HttpSession session) {

        AuthDTO user = userService.login(request);

        session.setAttribute("userId", user.getUserId());

        return ResponseEntity.ok(user);
    }
}
