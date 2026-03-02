package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

/**
 * Editable fields for social links and job availability status.
 */
@Data
public class SocialSectionDto {
    private List<SocialLinkDto> socialLinks;
    private boolean jobSearchActive;
    private String jobSearchTextActive;
    private String jobSearchTextInactive;
}
