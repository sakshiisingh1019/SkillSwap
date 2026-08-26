package com.skillswap.controller;

import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import com.skillswap.service.SwapRequestService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.skillswap.dto.SwapRequestResponse;

import java.util.List;

@RestController
@RequestMapping("/api/swaps")
public class SwapRequestController {

    private final SwapRequestService swapRequestService;

    public SwapRequestController(SwapRequestService swapRequestService) {
        this.swapRequestService = swapRequestService;
    }

    @PostMapping
    public ResponseEntity<SwapRequestResponse> createRequest(
            @RequestParam Long senderId,
            @RequestParam Long receiverId,
            @RequestParam String skillName) {

        SwapRequestResponse request = swapRequestService.createRequest(
                senderId, receiverId, skillName);

        if (request == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(request);
    }

    @GetMapping("/sent/{senderId}")
    public ResponseEntity<List<SwapRequestResponse>> getSentRequests(
            @PathVariable Long senderId) {

        return ResponseEntity.ok(
                swapRequestService.getSentRequests(senderId));
    }

    @GetMapping("/received/{receiverId}")
    public ResponseEntity<List<SwapRequestResponse>> getReceivedRequests(
            @PathVariable Long receiverId) {

        return ResponseEntity.ok(
                swapRequestService.getReceivedRequests(receiverId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SwapRequestResponse> getRequestById(
            @PathVariable Long id) {

        SwapRequestResponse request = swapRequestService.getRequestById(id);

        if (request == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(request);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<SwapRequestResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam SwapStatus status) {

        SwapRequestResponse updatedRequest =
                swapRequestService.updateStatus(id, status);

        if (updatedRequest == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedRequest);
    }
}