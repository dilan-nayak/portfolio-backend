package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

@Data
public class SkillCategoryDto {
    private String category;
    private List<String> techs;
    private String color;
}
