package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

/**
 * Editable fields for the Personal section in admin UI.
 */
@Data
public class PersonalSectionDto {
    private String name;
    private String title;
    private String subtitle;
    private String email;
    private String phone;
    private String location;
    private String heroImage;
    private Integer heroImagePositionX;
    private Integer heroImagePositionY;
    private Integer heroImageScale;
    private String aboutImage;
    private List<String> aboutImages;
    private String resumeUrl;
}
