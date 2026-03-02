package com.portfolio.study.dto;

import com.portfolio.study.entity.StudyPostStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class StudyPostDetailDto {
    private Long id;
    private String title;
    private String slug;
    private String topic;
    private String excerpt;
    private String content;
    private String coverImage;
    private List<String> tags;
    private StudyPostStatus status;
    private int likeCount;
    private int shareCount;
    private int commentCount;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<StudyCommentDto> comments;
}

