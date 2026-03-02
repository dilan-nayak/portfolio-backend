package com.portfolio.portfolio.controller;

import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.service.PortfolioProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Admin API protected by JWT token.
 */
@RestController
@RequestMapping("/api/admin/portfolio")
@RequiredArgsConstructor
public class PortfolioAdminController {

    private final PortfolioProfileService profileService;

    @GetMapping
    public ResponseEntity<PersonalDetailsDto> getAdminProfile() {
        return ResponseEntity.ok(profileService.getAdminProfile());
    }

    @GetMapping("/personal")
    public ResponseEntity<PersonalSectionDto> getPersonalSection() {
        return ResponseEntity.ok(profileService.getPersonalSection());
    }

    @GetMapping("/theme")
    public ResponseEntity<ThemeSettingsDto> getThemeSection() {
        return ResponseEntity.ok(profileService.getThemeSection());
    }

    @GetMapping("/sections")
    public ResponseEntity<SectionVisibilityDto> getSectionVisibilitySection() {
        return ResponseEntity.ok(profileService.getSectionVisibilitySection());
    }

    @GetMapping("/navbar")
    public ResponseEntity<NavbarSectionDto> getNavbarSection() {
        return ResponseEntity.ok(profileService.getNavbarSection());
    }

    @GetMapping("/about")
    public ResponseEntity<AboutSectionDto> getAboutSection() {
        return ResponseEntity.ok(profileService.getAboutSection());
    }

    @GetMapping("/skills")
    public ResponseEntity<List<SkillCategoryDto>> getSkillsSection() {
        return ResponseEntity.ok(profileService.getSkillsSection());
    }

    @GetMapping("/learning")
    public ResponseEntity<List<LearningItemDto>> getLearningSection() {
        return ResponseEntity.ok(profileService.getLearningSection());
    }

    @GetMapping("/experience")
    public ResponseEntity<List<ExperienceItemDto>> getExperienceSection() {
        return ResponseEntity.ok(profileService.getExperienceSection());
    }

    @GetMapping("/projects")
    public ResponseEntity<List<ProjectItemDto>> getProjectsSection() {
        return ResponseEntity.ok(profileService.getProjectsSection());
    }

    @GetMapping("/social")
    public ResponseEntity<SocialSectionDto> getSocialSection() {
        return ResponseEntity.ok(profileService.getSocialSection());
    }

    @PutMapping
    public ResponseEntity<PersonalDetailsDto> updateProfile(@Valid @RequestBody PersonalDetailsDto payload) {
        return ResponseEntity.ok(profileService.upsertAdminProfile(payload));
    }

    @PutMapping("/personal")
    public ResponseEntity<PersonalDetailsDto> updatePersonal(@RequestBody PersonalSectionDto payload) {
        return ResponseEntity.ok(profileService.updatePersonalSection(payload));
    }

    @PutMapping("/theme")
    public ResponseEntity<PersonalDetailsDto> updateTheme(@RequestBody ThemeSettingsDto payload) {
        return ResponseEntity.ok(profileService.updateThemeSection(payload));
    }

    @PutMapping("/sections")
    public ResponseEntity<PersonalDetailsDto> updateSections(@RequestBody SectionVisibilityDto payload) {
        return ResponseEntity.ok(profileService.updateSectionVisibility(payload));
    }

    @PutMapping("/about")
    public ResponseEntity<PersonalDetailsDto> updateAbout(@RequestBody AboutSectionDto payload) {
        return ResponseEntity.ok(profileService.updateAboutSection(payload));
    }

    @PutMapping("/skills")
    public ResponseEntity<PersonalDetailsDto> updateSkills(@RequestBody List<SkillCategoryDto> payload) {
        return ResponseEntity.ok(profileService.updateSkillsSection(payload));
    }

    @PutMapping("/learning")
    public ResponseEntity<PersonalDetailsDto> updateLearning(@RequestBody List<LearningItemDto> payload) {
        return ResponseEntity.ok(profileService.updateLearningSection(payload));
    }

    @PutMapping("/experience")
    public ResponseEntity<PersonalDetailsDto> updateExperience(@RequestBody List<ExperienceItemDto> payload) {
        return ResponseEntity.ok(profileService.updateExperienceSection(payload));
    }

    @PutMapping("/projects")
    public ResponseEntity<PersonalDetailsDto> updateProjects(@RequestBody List<ProjectItemDto> payload) {
        return ResponseEntity.ok(profileService.updateProjectsSection(payload));
    }

    @PutMapping("/social")
    public ResponseEntity<PersonalDetailsDto> updateSocial(@RequestBody SocialSectionDto payload) {
        return ResponseEntity.ok(profileService.updateSocialSection(payload));
    }

    @PutMapping("/navbar")
    public ResponseEntity<PersonalDetailsDto> updateNavbar(@RequestBody NavbarSectionDto payload) {
        return ResponseEntity.ok(profileService.updateNavbarSection(payload));
    }
}
