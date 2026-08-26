package com.skillswap.service;

import com.skillswap.entity.Skill;
import com.skillswap.entity.User;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserRepository;
import org.springframework.stereotype.Service;
import com.skillswap.dto.MatchResponse;
import com.skillswap.entity.SkillType;
import java.util.ArrayList;
import java.util.List;

@Service
public class SkillService {

    private final SkillRepository skillRepository;
    private final UserRepository userRepository;

    public SkillService(SkillRepository skillRepository,
                        UserRepository userRepository) {
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
    }

    public Skill addSkill(Long userId, Skill skill) {

        User user = userRepository.findById(userId)
                .orElse(null);

        if (user == null) {
            return null;
        }

        skill.setUser(user);

        return skillRepository.save(skill);
    }

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public List<Skill> getUserSkills(Long userId) {
        return skillRepository.findByUserId(userId);
    }

    public Skill getSkillById(Long id) {
        return skillRepository.findById(id)
                .orElse(null);
    }

    public boolean deleteSkill(Long id) {

        if (!skillRepository.existsById(id)) {
            return false;
        }

        skillRepository.deleteById(id);
        return true;
    }

    public List<MatchResponse> findMatchingSkills(Long userId) {

        List<Skill> userSkills = skillRepository.findByUserId(userId);

        List<MatchResponse> matches = new ArrayList<>();

        for (Skill skill : userSkills) {

            if (skill.getType() == SkillType.LEARN) {

                List<Skill> teachingSkills =
                        skillRepository.findByNameIgnoreCaseAndType(
                                skill.getName(),
                                SkillType.TEACH
                        );

                for (Skill teachingSkill : teachingSkills) {

                    if (!teachingSkill.getUser().getId().equals(userId)) {

                        User matchedUser = teachingSkill.getUser();

                        matches.add(new MatchResponse(
                                matchedUser.getId(),
                                matchedUser.getName(),
                                teachingSkill.getName(),
                                teachingSkill.getType().name()
                        ));
                    }
                }
            }
        }
        return matches;
    }
}