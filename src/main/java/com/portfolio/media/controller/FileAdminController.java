package com.portfolio.media.controller;

import com.portfolio.media.dto.FileUploadResponse;
import com.portfolio.media.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * Admin-only file upload APIs.
 */
@RestController
@RequestMapping("/api/admin/files")
@RequiredArgsConstructor
public class FileAdminController {

    private final FileStorageService fileStorageService;

    @PostMapping("/documents")
    public ResponseEntity<FileUploadResponse> uploadDocument(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeDocument(file);
        return ResponseEntity.ok(new FileUploadResponse(url));
    }

    @PostMapping("/images")
    public ResponseEntity<FileUploadResponse> uploadImage(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeImage(file);
        return ResponseEntity.ok(new FileUploadResponse(url));
    }
}
