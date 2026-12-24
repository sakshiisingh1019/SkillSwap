package com.skillswap.service;

import com.skillswap.dto.MatchResponse;
import com.skillswap.entity.Skill;
import com.skillswap.entity.SkillType;
import com.skillswap.entity.User;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserRepository;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillService(
            SkillRepository skillRepository,
            UserRepository userRepository) {

        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    // ADD SKILL
    public Skill addSkill(String userEmail, Skill skill) {

        User user = userRepository.findByEmail(userEmail)
                .orElse(null);

        if (user == null) {
            return null;
        }

        // Assign skill to the authenticated user
        skill.setUser(user);

        return skillRepository.save(skill);
    }

    // GET ALL SKILLS
    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    // GET LOGGED-IN USER'S SKILLS
    public List<Skill> getUserSkills(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElse(null);

        if (user == null) {
            return new ArrayList<>();
        }

        return skillRepository.findByUserId(user.getId());
    }

    // GET SKILL BY ID
    public Skill getSkillById(Long id) {

        return skillRepository.findById(id)
                .orElse(null);
    }

    // DELETE SKILL
    public boolean deleteSkill(Long id, String userEmail) {

        Skill skill = skillRepository.findById(id)
                .orElse(null);

        if (skill == null) {
            return false;
        }

        // Only the owner can delete their skill
        if (!skill.getUser().getEmail().equalsIgnoreCase(userEmail)) {
            return false;
        }

        skillRepository.delete(skill);

        return true;
    }

    // FIND MATCHING SKILLS
    public List<MatchResponse> findMatchingSkills(String userEmail) {

        User user = userRepository.findByEmail(userEmail)
                .orElse(null);

        List<MatchResponse> matches = new ArrayList<>();

        if (user == null) {
            return matches;
        }

        Long userId = user.getId();

        List<Skill> userSkills =
                skillRepository.findByUserId(userId);

        for (Skill skill : userSkills) {

            if (skill.getType() == SkillType.LEARN) {

                List<Skill> teachingSkills =
                        skillRepository.findBySkillNameIgnoreCaseAndType(
                                skill.getSkillName(),
                                SkillType.TEACH
                        );

                for (Skill teachingSkill : teachingSkills) {

                    if (!teachingSkill.getUser().getId().equals(userId)) {

                        User matchedUser = teachingSkill.getUser();

                        matches.add(new MatchResponse(
                                matchedUser.getId(),
                                matchedUser.getName(),
                                teachingSkill.getSkillName(),
                                teachingSkill.getType().name() ));
                    }
                }  }
        }
        return matches;
    }
}