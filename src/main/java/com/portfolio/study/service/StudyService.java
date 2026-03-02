package com.portfolio.study.service;

import com.portfolio.common.NotFoundException;
import com.portfolio.study.dto.StudyCommentCreateRequest;
import com.portfolio.study.dto.StudyCommentDto;
import com.portfolio.study.dto.StudyPostDetailDto;
import com.portfolio.study.dto.StudyPostSummaryDto;
import com.portfolio.study.dto.StudyPostUpsertRequest;
import com.portfolio.study.entity.StudyCommentEntity;
import com.portfolio.study.entity.StudyPostEntity;
import com.portfolio.study.entity.StudyPostStatus;
import com.portfolio.study.entity.StudyTagEntity;
import com.portfolio.study.repository.StudyCommentRepository;
import com.portfolio.study.repository.StudyPostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Handles study post lifecycle for admin and public readers.
 */
@Service
@RequiredArgsConstructor
public class StudyService {

    private static final List<String> ALLOWED_TOPICS = List.of(
            "Java",
            "System Design",
            "Frontend",
            "Database"
    );

    private final StudyPostRepository studyPostRepository;
    private final StudyCommentRepository studyCommentRepository;

    @Transactional(readOnly = true)
    public List<StudyPostSummaryDto> getAdminPosts() {
        return studyPostRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudyPostDetailDto getAdminPost(Long id) {
        StudyPostEntity post = getPostOrThrow(id);
        return toDetailDto(post, getCommentTree(id));
    }

    @Transactional
    public StudyPostDetailDto createAdminPost(StudyPostUpsertRequest request) {
        StudyPostEntity post = new StudyPostEntity();
        applyPostRequest(post, request, true);
        StudyPostEntity saved = studyPostRepository.save(post);
        return toDetailDto(saved, List.of());
    }

    @Transactional
    public StudyPostDetailDto updateAdminPost(Long id, StudyPostUpsertRequest request) {
        StudyPostEntity post = getPostOrThrow(id);
        applyPostRequest(post, request, false);
        StudyPostEntity saved = studyPostRepository.save(post);
        return toDetailDto(saved, getCommentTree(saved.getId()));
    }

    @Transactional
    public void deleteAdminPost(Long id) {
        if (!studyPostRepository.existsById(id)) {
            throw new NotFoundException("Study post not found");
        }
        studyPostRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<StudyPostSummaryDto> getPublishedPosts() {
        return studyPostRepository.findAllByStatusOrderByPublishedAtDesc(StudyPostStatus.PUBLISHED)
                .stream()
                .map(this::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudyPostDetailDto getPublishedPost(Long id) {
        StudyPostEntity post = studyPostRepository.findByIdAndStatus(id, StudyPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Study post not found"));
        return toDetailDto(post, getCommentTree(id));
    }

    @Transactional
    public int likePublishedPost(Long id) {
        StudyPostEntity post = studyPostRepository.findByIdAndStatus(id, StudyPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Study post not found"));
        post.setLikeCount(post.getLikeCount() + 1);
        return post.getLikeCount();
    }

    @Transactional
    public int sharePublishedPost(Long id) {
        StudyPostEntity post = studyPostRepository.findByIdAndStatus(id, StudyPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Study post not found"));
        post.setShareCount(post.getShareCount() + 1);
        return post.getShareCount();
    }

    @Transactional
    public List<StudyCommentDto> addComment(Long postId, StudyCommentCreateRequest request) {
        StudyPostEntity post = studyPostRepository.findByIdAndStatus(postId, StudyPostStatus.PUBLISHED)
                .orElseThrow(() -> new NotFoundException("Study post not found"));

        StudyCommentEntity comment = new StudyCommentEntity();
        comment.setAuthorName(request.getAuthorName().trim());
        comment.setContent(request.getContent().trim());

        if (request.getParentCommentId() != null) {
            StudyCommentEntity parent = studyCommentRepository.findByIdAndPostId(request.getParentCommentId(), postId)
                    .orElseThrow(() -> new NotFoundException("Parent comment not found"));
            parent.addReply(comment);
        } else {
            post.addComment(comment);
        }

        post.setCommentCount(post.getCommentCount() + 1);
        studyCommentRepository.save(comment);
        return getCommentTree(postId);
    }

    @Transactional
    public int likeComment(Long commentId) {
        StudyCommentEntity comment = studyCommentRepository.findById(commentId)
                .orElseThrow(() -> new NotFoundException("Comment not found"));
        comment.setLikeCount(comment.getLikeCount() + 1);
        return comment.getLikeCount();
    }

    private StudyPostEntity getPostOrThrow(Long id) {
        return studyPostRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Study post not found"));
    }

    private void applyPostRequest(StudyPostEntity post, StudyPostUpsertRequest request, boolean creating) {
        post.setTitle(request.getTitle().trim());
        post.setTopic(normalizeTopic(request.getTopic()));
        post.setExcerpt(sanitizeExcerpt(request.getExcerpt(), request.getContent()));
        post.setContent(request.getContent().trim());
        post.setCoverImage(request.getCoverImage() == null ? "" : request.getCoverImage().trim());
        post.setStatus(request.getStatus());

        if (creating || post.getSlug() == null || post.getSlug().isBlank()) {
            post.setSlug(createUniqueSlug(request.getTitle()));
        }

        if (request.getStatus() == StudyPostStatus.PUBLISHED && post.getPublishedAt() == null) {
            post.setPublishedAt(LocalDateTime.now());
        }

        post.getTags().clear();
        List<String> tagNames = normalizeTags(request.getTags());
        for (int i = 0; i < tagNames.size(); i++) {
            StudyTagEntity tag = new StudyTagEntity();
            tag.setSortOrder(i);
            tag.setName(tagNames.get(i));
            post.addTag(tag);
        }
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        Map<String, String> uniqueTags = new LinkedHashMap<>();
        for (String rawTag : tags) {
            if (rawTag == null) {
                continue;
            }
            String cleanTag = rawTag.trim();
            if (cleanTag.isBlank()) {
                continue;
            }
            uniqueTags.putIfAbsent(cleanTag.toLowerCase(Locale.ROOT), cleanTag);
            if (uniqueTags.size() == 4) {
                break;
            }
        }
        return Collections.unmodifiableList(new ArrayList<>(uniqueTags.values()));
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
            base = "study-note";
        }
        String slug = base;
        int suffix = 1;
        while (studyPostRepository.existsBySlug(slug)) {
            slug = base + "-" + suffix++;
        }
        return slug;
    }

    private String normalizeTopic(String topic) {
        if (topic == null || topic.isBlank()) {
            throw new IllegalArgumentException("Topic is required.");
        }

        String normalized = topic.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);

        return switch (normalized) {
            case "java" -> "Java";
            case "system design", "system designing", "system-design" -> "System Design";
            case "frontend", "front-end", "front end" -> "Frontend";
            case "database", "databases" -> "Database";
            default -> throw new IllegalArgumentException(
                    "Topic must be one of: Java, System Design, Frontend, Database."
            );
        };
    }

    private StudyPostSummaryDto toSummaryDto(StudyPostEntity post) {
        StudyPostSummaryDto dto = new StudyPostSummaryDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setSlug(post.getSlug());
        dto.setTopic(post.getTopic());
        dto.setExcerpt(post.getExcerpt());
        dto.setCoverImage(post.getCoverImage());
        dto.setTags(post.getTags().stream().map(StudyTagEntity::getName).toList());
        dto.setStatus(post.getStatus());
        dto.setLikeCount(post.getLikeCount());
        dto.setShareCount(post.getShareCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setPublishedAt(post.getPublishedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        return dto;
    }

    private StudyPostDetailDto toDetailDto(StudyPostEntity post, List<StudyCommentDto> comments) {
        StudyPostDetailDto dto = new StudyPostDetailDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setSlug(post.getSlug());
        dto.setTopic(post.getTopic());
        dto.setExcerpt(post.getExcerpt());
        dto.setContent(post.getContent());
        dto.setCoverImage(post.getCoverImage());
        dto.setTags(post.getTags().stream().map(StudyTagEntity::getName).toList());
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

    private List<StudyCommentDto> getCommentTree(Long postId) {
        List<StudyCommentEntity> comments = studyCommentRepository.findByPostIdOrderByCreatedAtAsc(postId);
        Map<Long, StudyCommentDto> byId = new LinkedHashMap<>();
        List<StudyCommentDto> roots = new ArrayList<>();

        for (StudyCommentEntity entity : comments) {
            StudyCommentDto dto = new StudyCommentDto();
            dto.setId(entity.getId());
            dto.setParentCommentId(entity.getParentComment() == null ? null : entity.getParentComment().getId());
            dto.setAuthorName(entity.getAuthorName());
            dto.setContent(entity.getContent());
            dto.setLikeCount(entity.getLikeCount());
            dto.setCreatedAt(entity.getCreatedAt());
            byId.put(dto.getId(), dto);
        }

        for (StudyCommentDto dto : byId.values()) {
            if (dto.getParentCommentId() == null) {
                roots.add(dto);
                continue;
            }
            StudyCommentDto parent = byId.get(dto.getParentCommentId());
            if (parent == null) {
                roots.add(dto);
            } else {
                parent.getReplies().add(dto);
            }
        }

        return roots;
    }
}
