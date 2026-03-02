package com.portfolio.portfolio.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Single aggregate root for portfolio content editable via admin panel.
 */
@Getter
@Setter
@Entity
@Table(name = "portfolio_profiles")
public class PortfolioProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 180)
    private String name;

    @Column(nullable = false, length = 180)
    private String title;

    @Lob
    @Column(nullable = false)
    private String subtitle;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(length = 100)
    private String phone;

    @Column(length = 255)
    private String location;

    @Lob
    @Column(nullable = false)
    private String about;

    @Lob
    @Column(nullable = false)
    private String heroImage;

    @Column
    private Integer heroImagePositionX = 50;

    @Column
    private Integer heroImagePositionY = 50;

    @Column
    private Integer heroImageScale = 100;

    @Lob
    @Column(nullable = false)
    private String aboutImage;

    @Column(length = 1024)
    private String navbarToggleImageClosed;

    @Column(length = 1024)
    private String navbarToggleImageOpen;

    @Column(length = 1024)
    private String resumeUrl;

    @Embedded
    private SectionVisibilityEmbeddable sectionVisibility = new SectionVisibilityEmbeddable();

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "appBg", column = @Column(name = "light_app_bg")),
            @AttributeOverride(name = "sectionBg", column = @Column(name = "light_section_bg")),
            @AttributeOverride(name = "surface1", column = @Column(name = "light_surface_1")),
            @AttributeOverride(name = "surface2", column = @Column(name = "light_surface_2")),
            @AttributeOverride(name = "surface3", column = @Column(name = "light_surface_3")),
            @AttributeOverride(name = "text1", column = @Column(name = "light_text_1")),
            @AttributeOverride(name = "text2", column = @Column(name = "light_text_2")),
            @AttributeOverride(name = "text3", column = @Column(name = "light_text_3")),
            @AttributeOverride(name = "border1", column = @Column(name = "light_border_1")),
            @AttributeOverride(name = "accent1", column = @Column(name = "light_accent_1")),
            @AttributeOverride(name = "accent2", column = @Column(name = "light_accent_2")),
            @AttributeOverride(name = "accentSoft", column = @Column(name = "light_accent_soft")),
            @AttributeOverride(name = "success", column = @Column(name = "light_success")),
            @AttributeOverride(name = "info", column = @Column(name = "light_info"))
    })
    private ThemePaletteEmbeddable lightTheme = new ThemePaletteEmbeddable();

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "appBg", column = @Column(name = "dark_app_bg")),
            @AttributeOverride(name = "sectionBg", column = @Column(name = "dark_section_bg")),
            @AttributeOverride(name = "surface1", column = @Column(name = "dark_surface_1")),
            @AttributeOverride(name = "surface2", column = @Column(name = "dark_surface_2")),
            @AttributeOverride(name = "surface3", column = @Column(name = "dark_surface_3")),
            @AttributeOverride(name = "text1", column = @Column(name = "dark_text_1")),
            @AttributeOverride(name = "text2", column = @Column(name = "dark_text_2")),
            @AttributeOverride(name = "text3", column = @Column(name = "dark_text_3")),
            @AttributeOverride(name = "border1", column = @Column(name = "dark_border_1")),
            @AttributeOverride(name = "accent1", column = @Column(name = "dark_accent_1")),
            @AttributeOverride(name = "accent2", column = @Column(name = "dark_accent_2")),
            @AttributeOverride(name = "accentSoft", column = @Column(name = "dark_accent_soft")),
            @AttributeOverride(name = "success", column = @Column(name = "dark_success")),
            @AttributeOverride(name = "info", column = @Column(name = "dark_info"))
    })
    private ThemePaletteEmbeddable darkTheme = new ThemePaletteEmbeddable();

    @Column(nullable = false)
    private boolean jobSearchActive;

    @Column(nullable = false, length = 255)
    private String jobSearchTextActive;

    @Column(nullable = false, length = 255)
    private String jobSearchTextInactive;

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<SkillCategoryEntity> skillCategories = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<LearningItemEntity> learningItems = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ExperienceCompanyEntity> experience = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<ProjectEntity> projects = new ArrayList<>();

    @OneToMany(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<SocialLinkEntity> socialLinks = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void clearChildren() {
        this.skillCategories.clear();
        this.learningItems.clear();
        this.experience.clear();
        this.projects.clear();
        this.socialLinks.clear();
    }
}
