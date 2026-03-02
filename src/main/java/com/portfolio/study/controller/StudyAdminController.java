package com.portfolio.study.controller;

import com.portfolio.study.dto.StudyPostDetailDto;
import com.portfolio.study.dto.StudyPostSummaryDto;
import com.portfolio.study.dto.StudyPostUpsertRequest;
import com.portfolio.study.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Admin study-note management APIs (JWT protected).
 */
@RestController
@RequestMapping("/api/admin/study")
@RequiredArgsConstructor
public class StudyAdminController {

    private final StudyService studyService;

    @GetMapping
    public ResponseEntity<List<StudyPostSummaryDto>> getAdminPosts() {
        return ResponseEntity.ok(studyService.getAdminPosts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyPostDetailDto> getAdminPost(@PathVariable Long id) {
        return ResponseEntity.ok(studyService.getAdminPost(id));
    }

    @PostMapping
    public ResponseEntity<StudyPostDetailDto> createPost(@Valid @RequestBody StudyPostUpsertRequest request) {
        return ResponseEntity.ok(studyService.createAdminPost(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudyPostDetailDto> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody StudyPostUpsertRequest request
    ) {
        return ResponseEntity.ok(studyService.updateAdminPost(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        studyService.deleteAdminPost(id);
        return ResponseEntity.noContent().build();
    }
}
