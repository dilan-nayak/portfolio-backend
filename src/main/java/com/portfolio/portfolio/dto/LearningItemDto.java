package com.portfolio.portfolio.dto;

import com.portfolio.portfolio.entity.LearningStatus;
import lombok.Data;

@Data
public class LearningItemDto {
    private String title;
    private String issuer;
    private String courseUrl;
    private String startDate;
    private String endDate;
    private Integer progress;
    private LearningStatus status;
}
