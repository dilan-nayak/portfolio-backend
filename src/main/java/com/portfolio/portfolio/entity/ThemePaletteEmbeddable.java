package com.portfolio.portfolio.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

/**
 * Color palette persisted for both light and dark modes.
 */
@Getter
@Setter
@Embeddable
public class ThemePaletteEmbeddable {

    @Column(name = "app_bg")
    private String appBg;

    @Column(name = "section_bg")
    private String sectionBg;

    @Column(name = "surface_1")
    private String surface1;

    @Column(name = "surface_2")
    private String surface2;

    @Column(name = "surface_3")
    private String surface3;

    @Column(name = "text_1")
    private String text1;

    @Column(name = "text_2")
    private String text2;

    @Column(name = "text_3")
    private String text3;

    @Column(name = "border_1")
    private String border1;

    @Column(name = "accent_1")
    private String accent1;

    @Column(name = "accent_2")
    private String accent2;

    @Column(name = "accent_soft")
    private String accentSoft;

    @Column(name = "success_color")
    private String success;

    @Column(name = "info_color")
    private String info;
}
