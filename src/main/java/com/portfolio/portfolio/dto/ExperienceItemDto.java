package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

@Data
public class ExperienceItemDto {
    private String company;
    private String companyDisplayName;
    private String companyUrl;
    private List<ExperienceRoleDto> roles;
}
