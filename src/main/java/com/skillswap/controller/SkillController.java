package com.skillswap.controller;

import com.skillswap.entity.Skill;
import com.skillswap.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.skillswap.dto.MatchResponse;
import java.util.List;

@RestController
@RequestMapping("/api/skills")
public class SkillController {

    private final SkillService skillService;

    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }

    @PostMapping("/user/{userId}")
    public ResponseEntity<Skill> addSkill(
            @PathVariable Long userId,
            @Valid @RequestBody Skill skill) {

        Skill savedSkill = skillService.addSkill(userId, skill);

        if (savedSkill == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(savedSkill);
    }

    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {
        return ResponseEntity.ok(skillService.getAllSkills());
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Skill>> getUserSkills(
            @PathVariable Long userId) {

        return ResponseEntity.ok(skillService.getUserSkills(userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(
            @PathVariable Long id) {

        boolean deleted = skillService.deleteSkill(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/user/{userId}/matches")
    public ResponseEntity<List<MatchResponse>> findMatches(
            @PathVariable Long userId) {

        List<MatchResponse> matches = skillService.findMatchingSkills(userId);
        return ResponseEntity.ok(matches);
    }

}