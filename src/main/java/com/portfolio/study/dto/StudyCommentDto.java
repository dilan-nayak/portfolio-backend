package com.portfolio.study.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class StudyCommentDto {
    private Long id;
    private Long parentCommentId;
    private String authorName;
    private String content;
    private int likeCount;
    private LocalDateTime createdAt;
    private List<StudyCommentDto> replies = new ArrayList<>();
}

