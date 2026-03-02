package com.portfolio.study.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Aggregate root for study post content and counters.
 */
@Getter
@Setter
@Entity
@Table(name = "study_posts")
public class StudyPostEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 240)
    private String title;

    @Column(nullable = false, unique = true, length = 280)
    private String slug;

    @Column(nullable = false, length = 120)
    private String topic;

    @Column(nullable = false, length = 800)
    private String excerpt;

    @Lob
    @Column(nullable = false)
    private String content;

    @Column(length = 1024)
    private String coverImage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private StudyPostStatus status = StudyPostStatus.DRAFT;

    @Column(nullable = false)
    private int likeCount = 0;

    @Column(nullable = false)
    private int shareCount = 0;

    @Column(nullable = false)
    private int commentCount = 0;

    @Column
    private LocalDateTime publishedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    private List<StudyTagEntity> tags = new ArrayList<>();

    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt ASC")
    private List<StudyCommentEntity> comments = new ArrayList<>();

    @PrePersist
    public void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void addTag(StudyTagEntity tag) {
        tag.setPost(this);
        this.tags.add(tag);
    }

    public void addComment(StudyCommentEntity comment) {
        comment.setPost(this);
        this.comments.add(comment);
    }
}

