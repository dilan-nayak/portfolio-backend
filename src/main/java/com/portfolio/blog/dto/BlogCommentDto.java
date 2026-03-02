package com.portfolio.blog.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class BlogCommentDto {
    private Long id;
    private Long parentCommentId;
    private String authorName;
    private String content;
    private int likeCount;
    private LocalDateTime createdAt;
    private List<BlogCommentDto> replies = new ArrayList<>();
}

