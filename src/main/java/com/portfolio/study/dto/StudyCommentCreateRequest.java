package com.portfolio.study.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Public payload to create comment or reply.
 */
@Data
public class StudyCommentCreateRequest {

    @NotBlank
    @Size(max = 120)
    private String authorName;

    @NotBlank
    @Size(max = 4000)
    private String content;

    private Long parentCommentId;
}

