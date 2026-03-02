package com.portfolio.portfolio.service;

import com.portfolio.common.NotFoundException;
import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.entity.PortfolioProfile;
import com.portfolio.portfolio.repository.PortfolioProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PortfolioProfileService {

    private final PortfolioProfileRepository profileRepository;
    private final PortfolioMapper mapper;

    @Transactional(readOnly = true)
    public PersonalDetailsDto getPublicProfile() {
        return mapper.toDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public PersonalDetailsDto getAdminProfile() {
        return mapper.toDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public PersonalSectionDto getPersonalSection() {
        return mapper.toPersonalSectionDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public ThemeSettingsDto getThemeSection() {
        return mapper.toThemeSettingsDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public SectionVisibilityDto getSectionVisibilitySection() {
        return mapper.toSectionVisibilityDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public NavbarSectionDto getNavbarSection() {
        return mapper.toNavbarSectionDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public AboutSectionDto getAboutSection() {
        return mapper.toAboutSectionDto(getOrThrow());
    }

    @Transactional(readOnly = true)
    public java.util.List<SkillCategoryDto> getSkillsSection() {
        return mapper.toSkillCategoryDtos(getOrThrow());
    }

    @Transactional(readOnly = true)
    public java.util.List<LearningItemDto> getLearningSection() {
        return mapper.toLearningItemDtos(getOrThrow());
    }

    @Transactional(readOnly = true)
    public java.util.List<ExperienceItemDto> getExperienceSection() {
        return mapper.toExperienceItemDtos(getOrThrow());
    }

    @Transactional(readOnly = true)
    public java.util.List<ProjectItemDto> getProjectsSection() {
        return mapper.toProjectItemDtos(getOrThrow());
    }

    @Transactional(readOnly = true)
    public SocialSectionDto getSocialSection() {
        return mapper.toSocialSectionDto(getOrThrow());
    }

    @Transactional
    public PersonalDetailsDto upsertAdminProfile(PersonalDetailsDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateEntity(payload, profile);
        PortfolioProfile saved = profileRepository.save(profile);
        return mapper.toDto(saved);
    }

    @Transactional
    public PersonalDetailsDto updatePersonalSection(PersonalSectionDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updatePersonalSection(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateThemeSection(ThemeSettingsDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateThemeSettings(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateSectionVisibility(SectionVisibilityDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateSectionVisibility(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateAboutSection(AboutSectionDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateAboutSection(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateSkillsSection(java.util.List<SkillCategoryDto> payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateSkills(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateLearningSection(java.util.List<LearningItemDto> payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateLearning(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateExperienceSection(java.util.List<ExperienceItemDto> payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateExperience(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateProjectsSection(java.util.List<ProjectItemDto> payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateProjects(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateSocialSection(SocialSectionDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateSocialSection(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional
    public PersonalDetailsDto updateNavbarSection(NavbarSectionDto payload) {
        PortfolioProfile profile = getOrThrow();
        mapper.updateNavbarSection(payload, profile);
        return mapper.toDto(profileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public PortfolioProfile getOrThrow() {
        return profileRepository.findTopByOrderByIdAsc()
                .orElseThrow(() -> new NotFoundException("Portfolio profile is not initialized"));
    }
}
