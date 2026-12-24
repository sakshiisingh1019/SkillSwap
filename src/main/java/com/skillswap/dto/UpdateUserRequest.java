package com.skillswap.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class UpdateUserRequest {
    @NotBlank(message = "Name is required")
    private String name;
    private String bio;
    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email")
    private String email;
    // Name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    // Bio
    public String getBio() {
        return bio;
    }
    public void setBio(String bio) {
        this.bio = bio;
    }
    // Email
    public String getEmail() {
        return email;
    }
    public void setEmail(String email) {
        this.email = email;
    }
}