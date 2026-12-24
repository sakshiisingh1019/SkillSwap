package com.skillswap.controller;
import com.skillswap.entity.Skill;
import com.skillswap.service.SkillService;
import com.skillswap.dto.MatchResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.skillswap.dto.SkillRequest;

@RestController
@RequestMapping("/api/skills")
public class SkillController {
    private final SkillService skillService;
    public SkillController(SkillService skillService) {
        this.skillService = skillService;
    }
    // ADD SKILL
    @PostMapping
    public ResponseEntity<Skill> addSkill(
            @Valid @RequestBody SkillRequest request,
            Authentication authentication) {

        Skill skill = new Skill();
        skill.setSkillName(request.getSkillName());
        skill.setType(request.getType());

        Skill savedSkill = skillService.addSkill(
                authentication.getName(), skill);

        if (savedSkill == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(savedSkill);
    }

    // GET ALL SKILLS
    @GetMapping
    public ResponseEntity<List<Skill>> getAllSkills() {

        return ResponseEntity.ok(
                skillService.getAllSkills());
    }

    // GET LOGGED-IN USER'S SKILLS
    @GetMapping("/my-skills")
    public ResponseEntity<List<Skill>> getUserSkills(
            Authentication authentication) {

        return ResponseEntity.ok(
                skillService.getUserSkills(
                        authentication.getName()));
    }

    // DELETE SKILL
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSkill(
            @PathVariable Long id,
            Authentication authentication) {

        boolean deleted = skillService.deleteSkill(
                id, authentication.getName());

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }
    // FIND MATCHING SKILLS
    @GetMapping("/my-matches")
    public ResponseEntity<List<MatchResponse>> findMatches(
            Authentication authentication) {

        List<MatchResponse> matches =
                skillService.findMatchingSkills(
                        authentication.getName());
        return ResponseEntity.ok(matches);
    }
}