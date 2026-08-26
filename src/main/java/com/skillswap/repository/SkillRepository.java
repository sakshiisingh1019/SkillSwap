package com.skillswap.repository;

import com.skillswap.entity.SkillType;
import com.skillswap.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByUserId(Long userId);

    List<Skill> findByNameIgnoreCaseAndType(String name, SkillType type);

    boolean existsByUserIdAndNameIgnoreCaseAndType(
            Long userId,
            String name,
            SkillType type
    );
}