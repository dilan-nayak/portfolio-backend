package com.portfolio.blog.dto;

import com.portfolio.blog.entity.BlogPostStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class BlogPostDetailDto {
    private Long id;
    private String title;
    private String slug;
    private String topic;
    private String excerpt;
    private String content;
    private String coverImage;
    private List<String> tags;
    private BlogPostStatus status;
    private int likeCount;
    private int shareCount;
    private int commentCount;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<BlogCommentDto> comments;
}

