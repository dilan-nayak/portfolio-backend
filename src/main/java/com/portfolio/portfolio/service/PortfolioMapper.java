package com.portfolio.portfolio.service;

import com.portfolio.portfolio.dto.*;
import com.portfolio.portfolio.entity.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Manual mapper to keep backend contract explicit and easy to evolve.
 */
@Component
public class PortfolioMapper {

    public PersonalDetailsDto toDto(PortfolioProfile profile) {
        PersonalDetailsDto dto = new PersonalDetailsDto();
        PersonalSectionDto personal = toPersonalSectionDto(profile);
        dto.setName(personal.getName());
        dto.setTitle(personal.getTitle());
        dto.setSubtitle(personal.getSubtitle());
        dto.setEmail(personal.getEmail());
        dto.setPhone(personal.getPhone());
        dto.setLocation(personal.getLocation());
        dto.setHeroImage(personal.getHeroImage());
        dto.setHeroImagePositionX(personal.getHeroImagePositionX());
        dto.setHeroImagePositionY(personal.getHeroImagePositionY());
        dto.setHeroImageScale(personal.getHeroImageScale());
        dto.setAboutImage(personal.getAboutImage());
        dto.setAboutImages(personal.getAboutImages());
        dto.setResumeUrl(personal.getResumeUrl());

        AboutSectionDto about = toAboutSectionDto(profile);
        dto.setAbout(about.getAbout());

        dto.setNavbarToggleImageClosed(toNavbarSectionDto(profile).getNavbarToggleImageClosed());
        dto.setNavbarToggleImageOpen(toNavbarSectionDto(profile).getNavbarToggleImageOpen());
        dto.setSectionVisibility(toSectionVisibilityDto(profile));
        dto.setThemeSettings(toThemeSettingsDto(profile));
        dto.setSkillCategories(toSkillCategoryDtos(profile));
        dto.setLearningItems(toLearningItemDtos(profile));
        dto.setExperience(toExperienceItemDtos(profile));
        dto.setProjects(toProjectItemDtos(profile));

        SocialSectionDto social = toSocialSectionDto(profile);
        dto.setSocialLinks(social.getSocialLinks());
        dto.setJobSearchActive(social.isJobSearchActive());
        dto.setJobSearchTextActive(social.getJobSearchTextActive());
        dto.setJobSearchTextInactive(social.getJobSearchTextInactive());

        return dto;
    }

    /**
     * Section-specific mapper used by admin boot APIs to avoid transferring
     * the full profile payload when only one section is needed.
     */
    public PersonalSectionDto toPersonalSectionDto(PortfolioProfile profile) {
        PersonalSectionDto dto = new PersonalSectionDto();
        dto.setName(profile.getName());
        dto.setTitle(profile.getTitle());
        dto.setSubtitle(profile.getSubtitle());
        dto.setEmail(profile.getEmail());
        dto.setPhone(profile.getPhone());
        dto.setLocation(profile.getLocation());
        dto.setHeroImage(profile.getHeroImage());
        dto.setHeroImagePositionX(profile.getHeroImagePositionX() == null ? 50 : profile.getHeroImagePositionX());
        dto.setHeroImagePositionY(profile.getHeroImagePositionY() == null ? 50 : profile.getHeroImagePositionY());
        dto.setHeroImageScale(profile.getHeroImageScale() == null ? 100 : profile.getHeroImageScale());
        List<String> aboutImages = AboutImageCodec.decode(profile.getAboutImage());
        dto.setAboutImages(aboutImages);
        dto.setAboutImage(aboutImages.isEmpty() ? "" : aboutImages.get(0));
        dto.setResumeUrl(profile.getResumeUrl() == null ? "" : profile.getResumeUrl());
        return dto;
    }

    public AboutSectionDto toAboutSectionDto(PortfolioProfile profile) {
        AboutSectionDto dto = new AboutSectionDto();
        dto.setAbout(profile.getAbout());
        dto.setAboutImages(AboutImageCodec.decode(profile.getAboutImage()));
        return dto;
    }

    public NavbarSectionDto toNavbarSectionDto(PortfolioProfile profile) {
        NavbarSectionDto dto = new NavbarSectionDto();
        dto.setNavbarToggleImageClosed(
                profile.getNavbarToggleImageClosed() == null ? "" : profile.getNavbarToggleImageClosed()
        );
        dto.setNavbarToggleImageOpen(
                profile.getNavbarToggleImageOpen() == null ? "" : profile.getNavbarToggleImageOpen()
        );
        return dto;
    }

    public SectionVisibilityDto toSectionVisibilityDto(PortfolioProfile profile) {
        SectionVisibilityDto dto = new SectionVisibilityDto();
        dto.setHome(profile.getSectionVisibility().getHome() == null || profile.getSectionVisibility().getHome());
        dto.setAbout(profile.getSectionVisibility().isAbout());
        dto.setSkills(profile.getSectionVisibility().isSkills());
        dto.setExperience(profile.getSectionVisibility().isExperience());
        dto.setProjects(profile.getSectionVisibility().isProjects());
        dto.setStudy(profile.getSectionVisibility().getStudy() == null || profile.getSectionVisibility().getStudy());
        dto.setBlog(profile.getSectionVisibility().getBlog() != null && profile.getSectionVisibility().getBlog());
        dto.setContact(profile.getSectionVisibility().isContact());
        return dto;
    }

    public ThemeSettingsDto toThemeSettingsDto(PortfolioProfile profile) {
        ThemeSettingsDto dto = new ThemeSettingsDto();
        dto.setLight(toThemePaletteDto(profile.getLightTheme()));
        dto.setDark(toThemePaletteDto(profile.getDarkTheme()));
        return dto;
    }

    public List<SkillCategoryDto> toSkillCategoryDtos(PortfolioProfile profile) {
        return profile.getSkillCategories().stream().map(item -> {
            SkillCategoryDto categoryDto = new SkillCategoryDto();
            categoryDto.setCategory(item.getCategory());
            categoryDto.setColor(item.getColor());
            categoryDto.setTechs(normalizeStrings(item.getTechs()));
            return categoryDto;
        }).toList();
    }

    public List<LearningItemDto> toLearningItemDtos(PortfolioProfile profile) {
        return profile.getLearningItems().stream().map(item -> {
            LearningItemDto learningItemDto = new LearningItemDto();
            learningItemDto.setTitle(item.getTitle());
            learningItemDto.setIssuer(item.getIssuer());
            learningItemDto.setCourseUrl(item.getCourseUrl());
            learningItemDto.setStartDate(item.getStartDate());
            learningItemDto.setEndDate(item.getEndDate());
            learningItemDto.setProgress(item.getProgress());
            learningItemDto.setStatus(item.getStatus());
            return learningItemDto;
        }).toList();
    }

    public List<ExperienceItemDto> toExperienceItemDtos(PortfolioProfile profile) {
        return profile.getExperience().stream().map(company -> {
            ExperienceItemDto itemDto = new ExperienceItemDto();
            itemDto.setCompany(company.getCompany());
            itemDto.setCompanyDisplayName(
                    company.getCompanyDisplayName() == null ? "" : company.getCompanyDisplayName()
            );
            itemDto.setCompanyUrl(company.getCompanyUrl());
            itemDto.setRoles(company.getRoles().stream().map(role -> {
                ExperienceRoleDto roleDto = new ExperienceRoleDto();
                roleDto.setTitle(role.getTitle());
                roleDto.setPeriod(role.getPeriod());
                roleDto.setDescription(role.getDescription());
                return roleDto;
            }).toList());
            return itemDto;
        }).toList();
    }

    public List<ProjectItemDto> toProjectItemDtos(PortfolioProfile profile) {
        return profile.getProjects().stream().map(project -> {
            ProjectItemDto projectDto = new ProjectItemDto();
            projectDto.setTitle(project.getTitle());
            projectDto.setCategory(project.getCategory());
            projectDto.setDescription(project.getDescription());
            projectDto.setImage(project.getImage());
            projectDto.setLiveUrl(project.getLiveUrl());
            projectDto.setGithubUrl(project.getGithubUrl());
            projectDto.setTechnologies(
                    normalizeStrings(project.getTechnologies().stream().map(ProjectTechnologyEntity::getTechnology).toList())
            );
            return projectDto;
        }).toList();
    }

    public SocialSectionDto toSocialSectionDto(PortfolioProfile profile) {
        SocialSectionDto dto = new SocialSectionDto();
        dto.setSocialLinks(profile.getSocialLinks().stream().map(link -> {
            SocialLinkDto socialLinkDto = new SocialLinkDto();
            socialLinkDto.setPlatform(link.getPlatform());
            socialLinkDto.setUrl(link.getUrl());
            socialLinkDto.setCustomIconUrl(link.getCustomIconUrl() == null ? "" : link.getCustomIconUrl());
            return socialLinkDto;
        }).toList());
        dto.setJobSearchActive(profile.isJobSearchActive());
        dto.setJobSearchTextActive(profile.getJobSearchTextActive());
        dto.setJobSearchTextInactive(profile.getJobSearchTextInactive());
        return dto;
    }

    public void updateEntity(PersonalDetailsDto dto, PortfolioProfile profile) {
        updatePersonalSection(toPersonalSectionDtoFromDetails(dto), profile);
        updateAboutSection(toAboutSectionDtoFromDetails(dto), profile);
        updateSectionVisibility(dto.getSectionVisibility(), profile);
        updateThemeSettings(dto.getThemeSettings(), profile);
        updateSkills(dto.getSkillCategories(), profile);
        updateLearning(dto.getLearningItems(), profile);
        updateExperience(dto.getExperience(), profile);
        updateProjects(dto.getProjects(), profile);
        updateSocialSection(toSocialSectionDtoFromDetails(dto), profile);
        updateNavbarSection(toNavbarSectionDtoFromDetails(dto), profile);
    }

    public void updatePersonalSection(PersonalSectionDto dto, PortfolioProfile profile) {
        profile.setName(dto.getName());
        profile.setTitle(dto.getTitle());
        profile.setSubtitle(dto.getSubtitle());
        profile.setEmail(dto.getEmail());
        profile.setPhone(dto.getPhone());
        profile.setLocation(dto.getLocation());
        profile.setHeroImage(dto.getHeroImage());
        profile.setHeroImagePositionX(clamp(dto.getHeroImagePositionX(), 0, 100, 50));
        profile.setHeroImagePositionY(clamp(dto.getHeroImagePositionY(), 0, 100, 50));
        profile.setHeroImageScale(clamp(dto.getHeroImageScale(), 100, 200, 100));
        List<String> aboutImages = dto.getAboutImages();
        if (aboutImages == null) {
            aboutImages = normalizeStrings(List.of(dto.getAboutImage()));
        }
        profile.setAboutImage(AboutImageCodec.encode(aboutImages));
        profile.setResumeUrl(dto.getResumeUrl() == null ? "" : dto.getResumeUrl());
    }

    public void updateAboutSection(AboutSectionDto dto, PortfolioProfile profile) {
        profile.setAbout(dto.getAbout());
        if (dto.getAboutImages() != null) {
            profile.setAboutImage(AboutImageCodec.encode(dto.getAboutImages()));
        }
    }

    public void updateSectionVisibility(SectionVisibilityDto dto, PortfolioProfile profile) {
        if (dto == null) {
            return;
        }
        profile.getSectionVisibility().setHome(dto.isHome());
        profile.getSectionVisibility().setAbout(dto.isAbout());
        profile.getSectionVisibility().setSkills(dto.isSkills());
        profile.getSectionVisibility().setExperience(dto.isExperience());
        profile.getSectionVisibility().setProjects(dto.isProjects());
        profile.getSectionVisibility().setStudy(dto.isStudy());
        profile.getSectionVisibility().setBlog(dto.isBlog());
        profile.getSectionVisibility().setContact(dto.isContact());
    }

    public void updateThemeSettings(ThemeSettingsDto dto, PortfolioProfile profile) {
        if (dto == null) {
            return;
        }
        if (dto.getLight() != null) {
            copyTheme(dto.getLight(), profile.getLightTheme());
        }
        if (dto.getDark() != null) {
            copyTheme(dto.getDark(), profile.getDarkTheme());
        }
    }

    public void updateSkills(List<SkillCategoryDto> skillCategories, PortfolioProfile profile) {
        profile.getSkillCategories().clear();
        int sort = 0;
        for (SkillCategoryDto categoryDto : safe(skillCategories)) {
            SkillCategoryEntity entity = new SkillCategoryEntity();
            entity.setSortOrder(sort++);
            entity.setCategory(categoryDto.getCategory());
            entity.setColor(categoryDto.getColor());
            entity.setTechs(normalizeStrings(categoryDto.getTechs()));
            entity.setProfile(profile);
            profile.getSkillCategories().add(entity);
        }
    }

    public void updateLearning(List<LearningItemDto> learningItems, PortfolioProfile profile) {
        profile.getLearningItems().clear();
        int sort = 0;
        for (LearningItemDto itemDto : safe(learningItems)) {
            LearningItemEntity entity = new LearningItemEntity();
            entity.setSortOrder(sort++);
            entity.setTitle(itemDto.getTitle());
            entity.setIssuer(itemDto.getIssuer());
            entity.setCourseUrl(itemDto.getCourseUrl() == null ? "" : itemDto.getCourseUrl());
            entity.setStartDate(itemDto.getStartDate());
            entity.setEndDate(itemDto.getEndDate());
            entity.setProgress(itemDto.getProgress() == null ? 0 : itemDto.getProgress());
            entity.setStatus(itemDto.getStatus() == null ? LearningStatus.IN_PROGRESS : itemDto.getStatus());
            entity.setProfile(profile);
            profile.getLearningItems().add(entity);
        }
    }

    public void updateExperience(List<ExperienceItemDto> experienceItems, PortfolioProfile profile) {
        profile.getExperience().clear();
        int sort = 0;
        for (ExperienceItemDto companyDto : safe(experienceItems)) {
            ExperienceCompanyEntity companyEntity = new ExperienceCompanyEntity();
            companyEntity.setSortOrder(sort++);
            companyEntity.setCompany(companyDto.getCompany());
            companyEntity.setCompanyDisplayName(
                    companyDto.getCompanyDisplayName() == null ? "" : companyDto.getCompanyDisplayName().trim()
            );
            companyEntity.setCompanyUrl(companyDto.getCompanyUrl() == null ? "" : companyDto.getCompanyUrl());
            companyEntity.setProfile(profile);

            int roleSort = 0;
            for (ExperienceRoleDto roleDto : safe(companyDto.getRoles())) {
                ExperienceRoleEntity roleEntity = new ExperienceRoleEntity();
                roleEntity.setSortOrder(roleSort++);
                roleEntity.setTitle(roleDto.getTitle());
                roleEntity.setPeriod(roleDto.getPeriod());
                roleEntity.setDescription(roleDto.getDescription());
                companyEntity.addRole(roleEntity);
            }
            profile.getExperience().add(companyEntity);
        }
    }

    public void updateProjects(List<ProjectItemDto> projects, PortfolioProfile profile) {
        profile.getProjects().clear();
        int sort = 0;
        for (ProjectItemDto projectDto : safe(projects)) {
            ProjectEntity projectEntity = new ProjectEntity();
            projectEntity.setSortOrder(sort++);
            projectEntity.setTitle(projectDto.getTitle());
            projectEntity.setCategory(projectDto.getCategory());
            projectEntity.setDescription(projectDto.getDescription());
            projectEntity.setImage(projectDto.getImage());
            projectEntity.setLiveUrl(projectDto.getLiveUrl());
            projectEntity.setGithubUrl(projectDto.getGithubUrl());
            projectEntity.setProfile(profile);

            int techSort = 0;
            for (String technology : normalizeStrings(projectDto.getTechnologies())) {
                ProjectTechnologyEntity technologyEntity = new ProjectTechnologyEntity();
                technologyEntity.setSortOrder(techSort++);
                technologyEntity.setTechnology(technology);
                projectEntity.addTechnology(technologyEntity);
            }

            profile.getProjects().add(projectEntity);
        }
    }

    public void updateSocialSection(SocialSectionDto dto, PortfolioProfile profile) {
        profile.setJobSearchActive(dto.isJobSearchActive());
        profile.setJobSearchTextActive(dto.getJobSearchTextActive());
        profile.setJobSearchTextInactive(dto.getJobSearchTextInactive());

        profile.getSocialLinks().clear();
        int sort = 0;
        for (SocialLinkDto socialLinkDto : safe(dto.getSocialLinks())) {
            SocialLinkEntity socialLinkEntity = new SocialLinkEntity();
            socialLinkEntity.setSortOrder(sort++);
            socialLinkEntity.setPlatform(socialLinkDto.getPlatform());
            socialLinkEntity.setUrl(socialLinkDto.getUrl());
            socialLinkEntity.setCustomIconUrl(
                    socialLinkDto.getCustomIconUrl() == null ? "" : socialLinkDto.getCustomIconUrl().trim()
            );
            socialLinkEntity.setProfile(profile);
            profile.getSocialLinks().add(socialLinkEntity);
        }
    }

    public void updateNavbarSection(NavbarSectionDto dto, PortfolioProfile profile) {
        if (dto == null) {
            return;
        }
        profile.setNavbarToggleImageClosed(
                dto.getNavbarToggleImageClosed() == null ? "" : dto.getNavbarToggleImageClosed().trim()
        );
        profile.setNavbarToggleImageOpen(
                dto.getNavbarToggleImageOpen() == null ? "" : dto.getNavbarToggleImageOpen().trim()
        );
    }

    private PersonalSectionDto toPersonalSectionDtoFromDetails(PersonalDetailsDto dto) {
        PersonalSectionDto personal = new PersonalSectionDto();
        personal.setName(dto.getName());
        personal.setTitle(dto.getTitle());
        personal.setSubtitle(dto.getSubtitle());
        personal.setEmail(dto.getEmail());
        personal.setPhone(dto.getPhone());
        personal.setLocation(dto.getLocation());
        personal.setHeroImage(dto.getHeroImage());
        personal.setHeroImagePositionX(dto.getHeroImagePositionX());
        personal.setHeroImagePositionY(dto.getHeroImagePositionY());
        personal.setHeroImageScale(dto.getHeroImageScale());
        personal.setAboutImage(dto.getAboutImage());
        personal.setAboutImages(dto.getAboutImages());
        personal.setResumeUrl(dto.getResumeUrl());
        return personal;
    }

    private AboutSectionDto toAboutSectionDtoFromDetails(PersonalDetailsDto dto) {
        AboutSectionDto about = new AboutSectionDto();
        about.setAbout(dto.getAbout());
        about.setAboutImages(dto.getAboutImages());
        return about;
    }

    private SocialSectionDto toSocialSectionDtoFromDetails(PersonalDetailsDto dto) {
        SocialSectionDto social = new SocialSectionDto();
        social.setSocialLinks(dto.getSocialLinks());
        social.setJobSearchActive(dto.isJobSearchActive());
        social.setJobSearchTextActive(dto.getJobSearchTextActive());
        social.setJobSearchTextInactive(dto.getJobSearchTextInactive());
        return social;
    }

    private NavbarSectionDto toNavbarSectionDtoFromDetails(PersonalDetailsDto dto) {
        NavbarSectionDto navbar = new NavbarSectionDto();
        navbar.setNavbarToggleImageClosed(dto.getNavbarToggleImageClosed());
        navbar.setNavbarToggleImageOpen(dto.getNavbarToggleImageOpen());
        return navbar;
    }

    private ThemePaletteDto toThemePaletteDto(ThemePaletteEmbeddable source) {
        ThemePaletteDto dto = new ThemePaletteDto();
        dto.setAppBg(source.getAppBg());
        dto.setSectionBg(source.getSectionBg());
        dto.setSurface1(source.getSurface1());
        dto.setSurface2(source.getSurface2());
        dto.setSurface3(source.getSurface3());
        dto.setText1(source.getText1());
        dto.setText2(source.getText2());
        dto.setText3(source.getText3());
        dto.setBorder1(source.getBorder1());
        dto.setAccent1(source.getAccent1());
        dto.setAccent2(source.getAccent2());
        dto.setAccentSoft(source.getAccentSoft());
        dto.setSuccess(source.getSuccess());
        dto.setInfo(source.getInfo());
        return dto;
    }

    private void copyTheme(ThemePaletteDto source, ThemePaletteEmbeddable target) {
        target.setAppBg(source.getAppBg());
        target.setSectionBg(source.getSectionBg());
        target.setSurface1(source.getSurface1());
        target.setSurface2(source.getSurface2());
        target.setSurface3(source.getSurface3());
        target.setText1(source.getText1());
        target.setText2(source.getText2());
        target.setText3(source.getText3());
        target.setBorder1(source.getBorder1());
        target.setAccent1(source.getAccent1());
        target.setAccent2(source.getAccent2());
        target.setAccentSoft(source.getAccentSoft());
        target.setSuccess(source.getSuccess());
        target.setInfo(source.getInfo());
    }

    private <T> List<T> safe(List<T> items) {
        return items == null ? List.of() : items;
    }

    private List<String> normalizeStrings(List<String> values) {
        if (values == null) {
            return new ArrayList<>();
        }
        return values.stream()
                .map(value -> value == null ? "" : value.trim())
                .filter(value -> !value.isEmpty())
                .toList();
    }

    private int clamp(Integer value, int min, int max, int fallback) {
        if (value == null) {
            return fallback;
        }
        return Math.max(min, Math.min(max, value));
    }
}
