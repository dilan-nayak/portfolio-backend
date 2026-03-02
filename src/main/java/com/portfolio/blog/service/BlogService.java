package com.portfolio.blog.service;

import com.portfolio.common.NotFoundException;
import com.portfolio.blog.dto.BlogCommentCreateRequest;
import com.portfolio.blog.dto.BlogCommentDto;
import com.portfolio.blog.dto.BlogPostDetailDto;
import com.portfolio.blog.dto.BlogPostSummaryDto;
import com.portfolio.blog.dto.BlogPostUpsertRequest;
import com.portfolio.blog.entity.BlogCommentEntity;
import com.portfolio.blog.entity.BlogPostEntity;
import com.portfolio.blog.entity.BlogPostStatus;
import com.portfolio.blog.entity.BlogTagEntity;
import com.portfolio.blog.repository.BlogCommentRepository;
import com.portfolio.blog.repository.BlogPostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Handles blog post lifecycle for admin and public readers.
 */
@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogPostRepository blogPostRepository;
    private final BlogCommentRepository blogCommentRepository;

    @Transactional(readOnly = true)
    public List<BlogPostSummaryDto> getAdminPosts() {
        return blogPostRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public BlogPostDetailDto getAdminPost(Long id) {
        BlogPostEntity post = getPostOrThrow(id);
        return toDetailDto(post, getCommentTree(id));
    }

    @Transactional
    public BlogPostDetailDto createAdminPost(BlogPostUpsertRequest request) {
        BlogPostEntity post = new BlogPostEntity();
        applyPostRequest(post, request, true);
        BlogPostEntity saved = blogPostRepository.save(post);
        return toDetailDto(saved, List.of());
    }

    @Transactional
    public BlogPostDetailDto updateAdminPost(Long id, BlogPostUpsertRequest request) {
        BlogPostEntity post = getPostOrThrow(id);
        applyPostRequest(post, request, false);
        BlogPostEntity saved = blogPostRepository.save(post);
        return toDetailDto(saved, getCommentTree(saved.getId()));
    }

    @Transactional
    public void deleteAdminPost(Long id) {
        if (!blogPostRepository.existsById(id)) {
            throw new NotFoundException("Blog post not found");
        }
        blogPostRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<BlogPostSummaryDto> getPublishedPosts() {
        return blogPostRepository.findAllByStatusOrderByPublishedAtDesc(BlogPostStatus.PUBLISHED)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public BlogPostDetailDto getPublishedPost(Long id) {
        BlogPostEntity post = blogPostRepository.findByIdAndStatus(id, BlogPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Blog post not found"));
        return toDetailDto(post, getCommentTree(id));
    }

    @Transactional
    public int likePublishedPost(Long id) {
        BlogPostEntity post = blogPostRepository.findByIdAndStatus(id, BlogPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Blog post not found"));
        post.setLikeCount(post.getLikeCount() + 1);
        return post.getLikeCount();
    }

    @Transactional
    public int sharePublishedPost(Long id) {
        BlogPostEntity post = blogPostRepository.findByIdAndStatus(id, BlogPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Blog post not found"));
        post.setShareCount(post.getShareCount() + 1);
        return post.getShareCount();
    }

    @Transactional
    public List<BlogCommentDto> addComment(Long postId, BlogCommentCreateRequest request) {
        BlogPostEntity post = blogPostRepository.findByIdAndStatus(postId, BlogPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Blog post not found"));

        BlogCommentEntity comment = new BlogCommentEntity();
        comment.setAuthorName(request.getAuthorName().trim());
        comment.setContent(request.getContent().trim());

        if (request.getParentCommentId() != null) {
            BlogCommentEntity parent = blogCommentRepository.findByIdAndPostId(request.getParentCommentId(), postId)
                    .orElseThrow(() -> new NotFoundException("Parent comment not found"));
            parent.addReply(comment);
        } else {
            post.addComment(comment);
        }

        post.setCommentCount(post.getCommentCount() + 1);
        blogCommentRepository.save(comment);
        return getCommentTree(postId);
    }

    @Transactional
    public int likeComment(Long commentId) {
        BlogCommentEntity comment = blogCommentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));
        comment.setLikeCount(comment.getLikeCount() + 1);
        return comment.getLikeCount();
    }

    private BlogPostEntity getPostOrThrow(Long id) {
        return blogPostRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Blog post not found"));
    }

    private void applyPostRequest(BlogPostEntity post, BlogPostUpsertRequest request, boolean creating) {
        post.setTitle(request.getTitle().trim());
        post.setTopic(request.getTopic().trim());
        post.setExcerpt(sanitizeExcerpt(request.getExcerpt(), request.getContent()));
        post.setContent(request.getContent().trim());
        post.setCoverImage(request.getCoverImage() == null ? "" : request.getCoverImage().trim());
        post.setStatus(request.getStatus());

        if (creating || post.getSlug() == null || post.getSlug().isBlank()) {
            post.setSlug(createUniqueSlug(request.getTitle()));
        }

        if (request.getStatus() == BlogPostStatus.PUBLISHED && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        }

        post.getTags().clear();
        List<String> tagNames = normalizeTags(request.getTags());
        for (int i = 0; i < tagNames.size(); i++) {
            BlogTagEntity tag = new BlogTagEntity();
            tag.setSortOrder(i);
            tag.setName(tagNames.get(i));
            post.addTag(tag);
        }
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        return tags.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .distinct()
                .limit(4)
                .toList();
    }

    private String sanitizeExcerpt(String excerpt, String content) {
        if (excerpt != null && !excerpt.trim().isBlank()) {
            return excerpt.trim();
        }
        String collapsed = content.replaceAll("\\s+", " ").trim();
        if (collapsed.length() <= 220) {
            return collapsed;
        }
        return collapsed.substring(0, 220) + "...";
    }

    private String createUniqueSlug(String title) {
        String base = title.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (base.isBlank()) {
            base = "post";
        }
        String slug = base;
        int suffix = 1;
        while (blogPostRepository.existsBySlug(slug)) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }

    private BlogPostSummaryDto toSummaryDto(BlogPostEntity post) {
        BlogPostSummaryDto dto = new BlogPostSummaryDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setSlug(post.getSlug());
        dto.setTopic(post.getTopic());
        dto.setExcerpt(post.getExcerpt());
        dto.setCoverImage(post.getCoverImage());
        dto.setTags(post.getTags().stream().map(BlogTagEntity::getName).toList());
        dto.setStatus(post.getStatus());
        dto.setLikeCount(post.getLikeCount());
        dto.setShareCount(post.getShareCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setPublishedAt(post.getPublishedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        return dto;
    }

    private BlogPostDetailDto toDetailDto(BlogPostEntity post, List<BlogCommentDto> comments) {
        BlogPostDetailDto dto = new BlogPostDetailDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setSlug(post.getSlug());
        dto.setTopic(post.getTopic());
        dto.setExcerpt(post.getExcerpt());
        dto.setContent(post.getContent());
        dto.setCoverImage(post.getCoverImage());
        dto.setTags(post.getTags().stream().map(BlogTagEntity::getName).toList());
        dto.setStatus(post.getStatus());
        dto.setLikeCount(post.getLikeCount());
        dto.setShareCount(post.getShareCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setPublishedAt(post.getPublishedAt());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        dto.setComments(comments);
        return dto;
    }

    private List<BlogCommentDto> getCommentTree(Long postId) {
        List<BlogCommentEntity> comments = blogCommentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        Map<Long, BlogCommentDto> byId = new LinkedHashMap<>();
        List<BlogCommentDto> roots = new ArrayList<>();

        for (BlogCommentEntity entity : comments) {
            BlogCommentDto dto = new BlogCommentDto();
            dto.setId(entity.getId());
            dto.setParentCommentId(entity.getParentComment() == null ? null : entity.getParentComment().getId());
            dto.setAuthorName(entity.getAuthorName());
            dto.setContent(entity.getContent());
            dto.setLikeCount(entity.getLikeCount());
            dto.setCreatedAt(entity.getCreatedAt());
            byId.put(dto.getId(), dto);
        }

        for (BlogCommentDto dto : byId.values()) {
            if (dto.getParentCommentId() == null) {
                roots.add(dto);
                continue;
            }
            BlogCommentDto parent = byId.get(dto.getParentCommentId());
            if (parent == null) {
                roots.add(dto);
            } else {
                parent.getReplies().add(dto);
            }
        }

        return roots;
    }
}

