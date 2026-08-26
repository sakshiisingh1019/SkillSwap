package com.skillswap.service;

import com.skillswap.entity.SkillType;
import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import com.skillswap.entity.User;
import com.skillswap.exception.InvalidSwapRequestException;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.SwapRequestRepository;
import com.skillswap.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.skillswap.dto.SwapRequestResponse;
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

    public SwapRequestResponse createRequest(Long senderId,
                                             Long receiverId,
                                             String skillName) {

        User sender = userRepository.findById(senderId)
                .orElse(null);

        User receiver = userRepository.findById(receiverId)
                .orElse(null);

        if (sender == null || receiver == null) {
            return null;
        }
        boolean receiverTeachesSkill =
                skillRepository.existsByUserIdAndNameIgnoreCaseAndType(
                        receiverId,
                        skillName,
                        SkillType.TEACH
                );

        if (!receiverTeachesSkill) {
            throw new InvalidSwapRequestException(
                    "Receiver does not teach the requested skill: " + skillName
            );
        }
        SwapRequest request = new SwapRequest();

        request.setSender(sender);
        request.setReceiver(receiver);
        request.setSkillName(skillName);
        request.setStatus(SwapStatus.PENDING);

        SwapRequest savedRequest = swapRequestRepository.save(request);

        return toResponse(savedRequest);
    }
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

    public List<SwapRequestResponse> getSentRequests(Long senderId) {

        List<SwapRequest> requests =
                swapRequestRepository.findBySenderId(senderId);

        List<SwapRequestResponse> responses = new ArrayList<>();

        for (SwapRequest request : requests) {
            responses.add(toResponse(request));
        }

        return responses;
    }

    public List<SwapRequestResponse> getReceivedRequests(Long receiverId) {

        List<SwapRequest> requests =
                swapRequestRepository.findByReceiverId(receiverId);

        List<SwapRequestResponse> responses = new ArrayList<>();

        for (SwapRequest request : requests) {
            responses.add(toResponse(request));
        }

        return responses;
    }

    public SwapRequestResponse getRequestById(Long id) {

        SwapRequest request = swapRequestRepository.findById(id)
                .orElse(null);

        if (request == null) {
            return null;
        }

        return toResponse(request);
    }

    public SwapRequestResponse updateStatus(Long id, SwapStatus status) {

        SwapRequest request = swapRequestRepository.findById(id)
                .orElse(null);

        if (request == null) {
            return null;
        }

        request.setStatus(status);

        SwapRequest updatedRequest = swapRequestRepository.save(request);

        return toResponse(updatedRequest);
    }
}