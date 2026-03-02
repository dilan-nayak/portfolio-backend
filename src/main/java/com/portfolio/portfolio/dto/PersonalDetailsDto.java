package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

/**
 * Main payload shared with frontend admin/public views.
 */
@Data
public class PersonalDetailsDto {
    private String name;
    private String title;
    private String subtitle;
    private String email;
    private String phone;
    private String location;
    private String about;
    private String heroImage;
    private Integer heroImagePositionX;
    private Integer heroImagePositionY;
    private Integer heroImageScale;
    private String aboutImage;
    private List<String> aboutImages;
    private String navbarToggleImageClosed;
    private String navbarToggleImageOpen;
    private String resumeUrl;
    private SectionVisibilityDto sectionVisibility;
    private List<SkillCategoryDto> skillCategories;
    private List<LearningItemDto> learningItems;
    private List<ExperienceItemDto> experience;
    private List<ProjectItemDto> projects;
    private List<SocialLinkDto> socialLinks;
    private ThemeSettingsDto themeSettings;
    private boolean jobSearchActive;
    private String jobSearchTextActive;
    private String jobSearchTextInactive;
}
