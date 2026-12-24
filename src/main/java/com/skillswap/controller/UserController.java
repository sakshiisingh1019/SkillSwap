package com.skillswap.controller;

import com.skillswap.dto.ProfileUpdateResponse;
import com.skillswap.dto.PublicUserResponse;
import com.skillswap.dto.UpdateUserRequest;
import com.skillswap.Security.UserService;
import jakarta.validation.Valid;
import com.skillswap.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.skillswap.dto.RegisterUserRequest;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // REGISTER
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(
            @Valid @RequestBody RegisterUserRequest request) {

        User registeredUser = userService.registerUser(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registeredUser);
    }

    // GET ALL PUBLIC PROFILES
    @GetMapping
    public ResponseEntity<List<PublicUserResponse>> getAllUsers() {

        return ResponseEntity.ok(userService.getAllUsers());
    }
    // GET PUBLIC PROFILE BY ID
    @GetMapping("/{id}")
    public ResponseEntity<PublicUserResponse> getUserById(
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }
    // UPDATE LOGGED-IN USER'S PROFILE ONLY
    @PutMapping("/me")
    public ResponseEntity<ProfileUpdateResponse> updateMyProfile(
            @Valid @RequestBody UpdateUserRequest request,
            Authentication authentication) {

        ProfileUpdateResponse updatedUser = userService.updateUser(
                authentication.getName(), request);

        return ResponseEntity.ok(updatedUser);
    }
}