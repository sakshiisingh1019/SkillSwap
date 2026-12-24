package com.skillswap.service;

import com.skillswap.entity.SkillType;
import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import com.skillswap.entity.User;
import com.skillswap.exception.InvalidSwapRequestException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.exception.UnauthorizedActionException;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.SwapRequestRepository;
import com.skillswap.repository.UserRepository;
import com.skillswap.dto.SwapRequestResponse;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
@Service
public class SwapRequestService {
    private final SwapRequestRepository swapRequestRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;

    public SwapRequestService(
            SwapRequestRepository swapRequestRepository,
            UserRepository userRepository,
            SkillRepository skillRepository) {

        this.swapRequestRepository = swapRequestRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
    }

    // CREATE SWAP REQUEST
    public SwapRequestResponse createRequest(
            String senderEmail, Long receiverId, String skillName) {

        User sender = userRepository.findByEmail(senderEmail)
                .orElse(null);

        User receiver = userRepository.findById(receiverId)
                .orElse(null);

        if (sender == null || receiver == null) {
            return null;
        }

        Long senderId = sender.getId();

        // Prevent self-requests
        if (senderId.equals(receiverId)) {
            throw new InvalidSwapRequestException(
                    "You cannot send a swap request to yourself.");
        }

        // Prevent duplicate pending requests
        boolean alreadyExists =
                swapRequestRepository
                        .existsBySenderIdAndReceiverIdAndSkillNameIgnoreCaseAndStatus(
                                senderId,
                                receiverId,
                                skillName,
                                SwapStatus.PENDING);

        if (alreadyExists) {
            throw new InvalidSwapRequestException(
                    "A pending request for this skill already exists.");
        }

        // Verify receiver teaches the requested skill
        boolean receiverTeachesSkill =
                skillRepository.existsByUserIdAndSkillNameIgnoreCaseAndType(
                        receiverId,
                        skillName,
                        SkillType.TEACH);

        if (!receiverTeachesSkill) {
            throw new InvalidSwapRequestException(
                    "Receiver does not teach the requested skill: " + skillName);
        }

        SwapRequest request = new SwapRequest();

        request.setSender(sender);
        request.setReceiver(receiver);
        request.setSkillName(skillName);
        request.setStatus(SwapStatus.PENDING);

        SwapRequest savedRequest = swapRequestRepository.save(request);

        return toResponse(savedRequest);
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private SwapRequestResponse toResponse(SwapRequest request) {

        return new SwapRequestResponse(
                request.getId(),
                request.getSender().getId(),
                request.getSender().getName(),
                request.getReceiver().getId(),
                request.getReceiver().getName(),
                request.getSkillName(),
                request.getStatus().name()
        );
    }

    // GET SENT REQUESTS - LOGGED-IN USER ONLY
    public List<SwapRequestResponse> getSentRequests(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        List<SwapRequest> requests =
                swapRequestRepository.findBySenderId(user.getId());

        List<SwapRequestResponse> responses = new ArrayList<>();

        for (SwapRequest request : requests) {
            responses.add(toResponse(request));
        }

        return responses;
    }

    // GET RECEIVED REQUESTS - LOGGED-IN USER ONLY
    public List<SwapRequestResponse> getReceivedRequests(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        List<SwapRequest> requests =
                swapRequestRepository.findByReceiverId(user.getId());

        List<SwapRequestResponse> responses = new ArrayList<>();

        for (SwapRequest request : requests) {
            responses.add(toResponse(request));
        }

        return responses;
    }

    // GET REQUEST BY ID - SENDER OR RECEIVER ONLY
    public SwapRequestResponse getRequestById(
            Long id, String loggedInEmail) {

        SwapRequest request = swapRequestRepository.findById(id)
                .orElse(null);

        if (request == null) {
            return null;
        }

        boolean isSender =
                request.getSender().getEmail().equalsIgnoreCase(loggedInEmail);
        boolean isReceiver =
                request.getReceiver().getEmail().equalsIgnoreCase(loggedInEmail);
        if (!isSender && !isReceiver) {
            throw new UnauthorizedActionException(
                    "You are not authorized to view this swap request.");
        }

        return toResponse(request);
    }

    // UPDATE REQUEST STATUS
    public SwapRequestResponse updateStatus(
            Long id, SwapStatus status, String loggedInEmail) {

        SwapRequest request = swapRequestRepository.findById(id)
                .orElse(null);

        if (request == null) {
            return null;
        }
        // Only receiver can update
        if (!request.getReceiver().getEmail().equalsIgnoreCase(loggedInEmail)) {            throw new UnauthorizedActionException(
                    "Only the receiver can update the request status.");
        }
        // Only pending requests can be updated
        if (request.getStatus() != SwapStatus.PENDING) {
            throw new InvalidSwapRequestException(
                    "Only pending requests can be updated.");
        }
        // Only ACCEPTED or REJECTED allowed
        if (status != SwapStatus.ACCEPTED &&
                status != SwapStatus.REJECTED) {
            throw new InvalidSwapRequestException(
                    "Only ACCEPTED or REJECTED status is allowed.");
        }
        request.setStatus(status);
        SwapRequest updatedRequest =
                swapRequestRepository.save(request);
        return toResponse(updatedRequest);
    }
}