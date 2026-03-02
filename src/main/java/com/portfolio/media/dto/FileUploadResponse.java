package com.portfolio.media.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Response contract returned after successful file upload.
 */
@Data
@AllArgsConstructor
public class FileUploadResponse {
    private String url;
}
