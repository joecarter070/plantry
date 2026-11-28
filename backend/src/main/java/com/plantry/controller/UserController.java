package com.plantry.controller;

import com.plantry.dto.AuthDTO;
import com.plantry.service.UserService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/* [Demo 3]
This REST controller exposes the /api/users endpoints for account registration and login.
*/
@CrossOrigin(origins = "http://localhost:5173")
@RestController 
@RequestMapping("api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService){
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthDTO> register(@RequestBody AuthDTO request){
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDTO> login(@RequestBody AuthDTO request){
        return ResponseEntity.ok(userService.login(request));
    }
}
