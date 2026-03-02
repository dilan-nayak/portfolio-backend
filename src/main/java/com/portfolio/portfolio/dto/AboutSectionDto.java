package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

/**
 * Editable fields for the About section in admin UI.
 */
@Data
public class AboutSectionDto {
    private String about;
    private List<String> aboutImages;
}
