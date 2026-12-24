package com.skillswap.Security;
import com.skillswap.dto.RegisterUserRequest;
import com.skillswap.dto.PublicUserResponse;
import com.skillswap.dto.ProfileUpdateResponse;
import com.skillswap.dto.UpdateUserRequest;
import com.skillswap.entity.User;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.UserRepository;
import com.skillswap.exception.EmailAlreadyExistsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // GET ALL PUBLIC PROFILES
    public List<PublicUserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(PublicUserResponse::new)
                .toList();
    }

    // GET PUBLIC PROFILE BY ID
    public PublicUserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " + id));

        return new PublicUserResponse(user);
    }

    // REGISTER USER
    public User registerUser(RegisterUserRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException(
                    "This email is already registered."
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setBio(request.getBio());

        return userRepository.save(user);
    }

    // UPDATE LOGGED-IN USER'S PROFILE
    public ProfileUpdateResponse updateUser(
            String email, UpdateUserRequest request) {

        User existingUser = userRepository.findByEmail(
                        email.trim().toLowerCase()
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Check whether the user attempted to change their email
        boolean emailChangeAttempted =
                request.getEmail() != null &&
                        !request.getEmail().equalsIgnoreCase(existingUser.getEmail());

        // Update only name and bio
        existingUser.setName(request.getName());
        existingUser.setBio(request.getBio());

        User updatedUser = userRepository.save(existingUser);

        String emailMessage = emailChangeAttempted
                ? "Email address cannot be updated."
                : null;

        return new ProfileUpdateResponse(
                "Profile updated successfully.",
                false,
                emailMessage,
                new PublicUserResponse(updatedUser)
        );
    }
}