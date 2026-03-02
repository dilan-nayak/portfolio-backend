package com.portfolio.blog.controller;

import com.portfolio.blog.dto.BlogPostDetailDto;
import com.portfolio.blog.dto.BlogPostSummaryDto;
import com.portfolio.blog.dto.BlogPostUpsertRequest;
import com.portfolio.blog.service.BlogService;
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
 * Admin blog management APIs (JWT protected).
 */
@RestController
@RequestMapping("/api/admin/blogs")
@RequiredArgsConstructor
public class BlogAdminController {

    private final BlogService blogService;

    @GetMapping
    public ResponseEntity<List<BlogPostSummaryDto>> getAdminPosts() {
        return ResponseEntity.ok(blogService.getAdminPosts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BlogPostDetailDto> getAdminPost(@PathVariable Long id) {
        return ResponseEntity.ok(blogService.getAdminPost(id));
    }

    @PostMapping
    public ResponseEntity<BlogPostDetailDto> createPost(@Valid @RequestBody BlogPostUpsertRequest request) {
        return ResponseEntity.ok(blogService.createAdminPost(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BlogPostDetailDto> updatePost(
            @PathVariable Long id,
            @Valid @RequestBody BlogPostUpsertRequest request
    ) {
        return ResponseEntity.ok(blogService.updateAdminPost(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        blogService.deleteAdminPost(id);
        return ResponseEntity.noContent().build();
    }
}

