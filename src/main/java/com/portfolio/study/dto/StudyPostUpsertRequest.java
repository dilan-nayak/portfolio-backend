package com.portfolio.study.dto;

import com.portfolio.study.entity.StudyPostStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * Shared create/update payload for admin study editor.
 */
@Data
public class StudyPostUpsertRequest {

    @NotBlank
    @Size(max = 240)
    private String title;

    @NotBlank
    @Size(max = 120)
    private String topic;

    @Size(max = 800)
    private String excerpt;

    @NotBlank
    private String content;

    @Size(max = 1024)
    private String coverImage;

    @Size(max = 4)
    private List<@Size(max = 60) String> tags;

    @NotNull
    private StudyPostStatus status;
}

