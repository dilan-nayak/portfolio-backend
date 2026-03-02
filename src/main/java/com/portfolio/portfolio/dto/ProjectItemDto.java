package com.portfolio.portfolio.dto;

import lombok.Data;

import java.util.List;

@Data
public class ProjectItemDto {
    private String title;
    private String category;
    private String description;
    private String image;
    private List<String> technologies;
    private String liveUrl;
    private String githubUrl;
}
