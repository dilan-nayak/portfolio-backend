package com.portfolio.portfolio.config;

import com.portfolio.portfolio.dto.*;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Central place for initial portfolio defaults.
 */
@Component
public class DefaultPortfolioFactory {

    public PersonalDetailsDto createDefault() {
        PersonalDetailsDto dto = new PersonalDetailsDto();
        dto.setName("Your Name");
        dto.setTitle("");
        dto.setSubtitle("");
        dto.setEmail("");
        dto.setPhone("");
        dto.setLocation("");
        dto.setAbout("");
        dto.setHeroImage("");
        dto.setHeroImagePositionX(50);
        dto.setHeroImagePositionY(50);
        dto.setHeroImageScale(100);
        dto.setAboutImage("");
        dto.setAboutImages(List.of());
        dto.setNavbarToggleImageClosed("");
        dto.setNavbarToggleImageOpen("");
        dto.setResumeUrl("");

        SectionVisibilityDto sectionVisibility = new SectionVisibilityDto();
        sectionVisibility.setHome(true);
        sectionVisibility.setAbout(true);
        sectionVisibility.setSkills(true);
        sectionVisibility.setExperience(true);
        sectionVisibility.setProjects(true);
        sectionVisibility.setStudy(true);
        sectionVisibility.setBlog(false);
        sectionVisibility.setContact(true);
        dto.setSectionVisibility(sectionVisibility);

        dto.setSkillCategories(List.of());
        dto.setLearningItems(List.of());
        dto.setExperience(List.of());
        dto.setProjects(List.of());
        dto.setSocialLinks(List.of());
        dto.setJobSearchActive(false);
        dto.setJobSearchTextActive("");
        dto.setJobSearchTextInactive("");

        ThemeSettingsDto settings = new ThemeSettingsDto();
        settings.setLight(lightPalette());
        settings.setDark(darkPalette());
        dto.setThemeSettings(settings);

        return dto;
    }

    private ThemePaletteDto lightPalette() {
        ThemePaletteDto p = new ThemePaletteDto();
        p.setAppBg("#F2ECE3");
        p.setSectionBg("#E9E1D4");
        p.setSurface1("#FAF4E9");
        p.setSurface2("#F0E5D4");
        p.setSurface3("#E3D4BE");
        p.setText1("#2D2724");
        p.setText2("#5F544C");
        p.setText3("#7E7167");
        p.setBorder1("#D2C2AA");
        p.setAccent1("#A63A2D");
        p.setAccent2("#7E2B22");
        p.setAccentSoft("rgba(166, 58, 45, 0.14)");
        p.setSuccess("#4E8762");
        p.setInfo("#5D7D97");
        return p;
    }

    private ThemePaletteDto darkPalette() {
        ThemePaletteDto p = new ThemePaletteDto();
        p.setAppBg("#0A0B0D");
        p.setSectionBg("#101216");
        p.setSurface1("#151922");
        p.setSurface2("#1C2230");
        p.setSurface3("#262E40");
        p.setText1("#F3F4F6");
        p.setText2("#B8BFCC");
        p.setText3("#8892A6");
        p.setBorder1("#2D3648");
        p.setAccent1("#C6A15B");
        p.setAccent2("#8E7340");
        p.setAccentSoft("rgba(198, 161, 91, 0.16)");
        p.setSuccess("#5E9A72");
        p.setInfo("#6D8FB1");
        return p;
    }
}
