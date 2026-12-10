package com.plantry.controller;

import com.plantry.dto.AuthDTO;
import com.plantry.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Handles account registration, login and server-side logout. */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class UserController {
    private final UserService userService;

    /** @param userService account service */
    public UserController(UserService userService) { this.userService = userService; }

    /**
     * Registers the account and establishes an authenticated session.
     * @param credentials registration data
     * @param request HTTP request
     * @return new account response
     */
    @PostMapping("/register")
    public ResponseEntity<AuthDTO> register(@RequestBody AuthDTO credentials, HttpServletRequest request) {
        AuthDTO user = userService.register(credentials);
        establishSession(request, user.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    /**
     * Verifies credentials and establishes a fresh session.
     * @param credentials login data
     * @param request HTTP request
     * @return authenticated account response
     */
    @PostMapping("/login")
    public ResponseEntity<AuthDTO> login(@RequestBody AuthDTO credentials, HttpServletRequest request) {
        AuthDTO user = userService.login(credentials);
        establishSession(request, user.getUserId());
        return ResponseEntity.ok(user);
    }

    /**
     * Invalidates the server-side session, even if the client retains its cookie.
     * @param request current HTTP request
     * @return HTTP 204
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.noContent().build();
    }

    /**
     * Replaces any prior session to prevent session fixation after authentication.
     * @param request current HTTP request
     * @param userId verified account identifier
     */
    private void establishSession(HttpServletRequest request, String userId) {
        HttpSession previous = request.getSession(false);
        if (previous != null) previous.invalidate();
        request.getSession(true).setAttribute("userId", userId);
    }
}
