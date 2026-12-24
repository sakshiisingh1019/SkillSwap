package com.skillswap.repository;

import com.skillswap.entity.SwapRequest;
import com.skillswap.entity.SwapStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SwapRequestRepository extends JpaRepository<SwapRequest, Long> {

    List<SwapRequest> findBySenderId(Long senderId);

    List<SwapRequest> findByReceiverId(Long receiverId);

    boolean existsBySenderIdAndReceiverIdAndSkillNameIgnoreCaseAndStatus(
            Long senderId,
            Long receiverId,
            String skillName,
            SwapStatus status
    );
}