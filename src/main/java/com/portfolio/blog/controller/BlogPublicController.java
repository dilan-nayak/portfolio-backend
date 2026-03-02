package com.portfolio.blog.controller;

import com.portfolio.blog.dto.BlogCommentCreateRequest;
import com.portfolio.blog.dto.BlogCommentDto;
import com.portfolio.blog.dto.BlogPostDetailDto;
import com.portfolio.blog.dto.BlogPostSummaryDto;
import com.portfolio.common.dto.CountResponse;
import com.portfolio.blog.service.BlogService;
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
 * Public read + interaction APIs for blog pages.
 */
@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogPublicController {

    private final BlogService blogService;

    @GetMapping
    public ResponseEntity<List<BlogPostSummaryDto>> getPublishedPosts() {
        return ResponseEntity.ok(blogService.getPublishedPosts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogPostDetailDto> getPublishedPost(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.getPublishedPost(id));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<CountResponse> likePost(@PathVariable Long id) {
        return ResponseEntity.ok(new CountResponse(blogService.likePublishedPost(id)));
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<CountResponse> sharePost(@PathVariable Long id) {
        return ResponseEntity.ok(new CountResponse(blogService.sharePublishedPost(id)));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<List<BlogCommentDto>> addComment(
            @PathVariable Long id,
            @Valid @RequestBody BlogCommentCreateRequest request
    ) {
        return ResponseEntity.ok(blogService.addComment(id, request));
    }

    @PostMapping("/comments/{commentId}/like")
    public ResponseEntity<CountResponse> likeComment(@PathVariable Long commentId) {
        return ResponseEntity.ok(new CountResponse(blogService.likeComment(commentId)));
    }
}

