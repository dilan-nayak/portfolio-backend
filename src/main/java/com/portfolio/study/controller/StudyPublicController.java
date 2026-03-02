package com.portfolio.study.controller;

import com.portfolio.study.dto.StudyCommentCreateRequest;
import com.portfolio.study.dto.StudyCommentDto;
import com.portfolio.study.dto.StudyPostDetailDto;
import com.portfolio.study.dto.StudyPostSummaryDto;
import com.portfolio.common.dto.CountResponse;
import com.portfolio.study.service.StudyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Public read + interaction APIs for study notes.
 */
@RestController
@RequestMapping("/api/study")
@RequiredArgsConstructor
public class StudyPublicController {

    private final StudyService studyService;

    @GetMapping
    public ResponseEntity<List<StudyPostSummaryDto>> getPublishedPosts() {
        return ResponseEntity.ok(studyService.getPublishedPosts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudyPostDetailDto> getPublishedPost(@PathVariable Long id) {
        return ResponseEntity.ok(studyService.getPublishedPost(id));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<CountResponse> likePost(@PathVariable Long id) {
        return ResponseEntity.ok(new CountResponse(studyService.likePublishedPost(id)));
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<CountResponse> sharePost(@PathVariable Long id) {
        return ResponseEntity.ok(new CountResponse(studyService.sharePublishedPost(id)));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<List<StudyCommentDto>> addComment(
            @PathVariable Long id,
            @Valid @RequestBody StudyCommentCreateRequest request
    ) {
        return ResponseEntity.ok(studyService.addComment(id, request));
    }

    @PostMapping("/comments/{commentId}/like")
    public ResponseEntity<CountResponse> likeComment(@PathVariable Long commentId) {
        return ResponseEntity.ok(new CountResponse(studyService.likeComment(commentId)));
    }
}
