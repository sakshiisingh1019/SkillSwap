package com.skillswap.controller;

import com.skillswap.dto.SwapRequestResponse;
import com.skillswap.entity.SwapStatus;
import com.skillswap.service.SwapRequestService;

import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/swaps")
public class SwapRequestController {

    private final SwapRequestService swapRequestService;

    public SwapRequestController(SwapRequestService swapRequestService) {
        this.swapRequestService = swapRequestService;
    }

    // CREATE SWAP REQUEST
    @PostMapping
    public ResponseEntity<SwapRequestResponse> createRequest(
            @RequestParam Long receiverId,
            @RequestParam String skillName,
            Authentication authentication) {

        SwapRequestResponse request =
                swapRequestService.createRequest(
                        authentication.getName(),
                        receiverId,
                        skillName);

        if (request == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }

    // GET LOGGED-IN USER'S SENT REQUESTS
    @GetMapping("/sent")
    public ResponseEntity<List<SwapRequestResponse>> getSentRequests(
            Authentication authentication) {
        return ResponseEntity.ok(
                swapRequestService.getSentRequests(
                        authentication.getName()));
    }
    // GET LOGGED-IN USER'S RECEIVED REQUESTS
    @GetMapping("/received")
    public ResponseEntity<List<SwapRequestResponse>> getReceivedRequests(
            Authentication authentication) {
        return ResponseEntity.ok(
                swapRequestService.getReceivedRequests(
                        authentication.getName()));
    }
    // GET REQUEST BY ID - SENDER OR RECEIVER ONLY
    @GetMapping("/{id}")
    public ResponseEntity<SwapRequestResponse> getRequestById(
            @PathVariable Long id,
            Authentication authentication) {

        SwapRequestResponse request =
                swapRequestService.getRequestById(
                        id, authentication.getName());
        if (request == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(request);
    }
    // ACCEPT OR REJECT REQUEST
    @PutMapping("/{id}/status")
    public ResponseEntity<SwapRequestResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam SwapStatus status,
            Authentication authentication) {
        SwapRequestResponse updatedRequest =
                swapRequestService.updateStatus(
                        id, status, authentication.getName());
        if (updatedRequest == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updatedRequest);
    }
}