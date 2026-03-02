package com.portfolio.blog.repository;

import com.portfolio.blog.entity.BlogPostEntity;
import com.portfolio.blog.entity.BlogPostStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogPostRepository extends JpaRepository<BlogPostEntity, Long> {
    List<BlogPostEntity> findAllByOrderByUpdatedAtDesc();

    List<BlogPostEntity> findAllByStatusOrderByPublishedAtDesc(BlogPostStatus status);

    Optional<BlogPostEntity> findByIdAndStatus(Long id, BlogPostStatus status);

    boolean existsBySlug(String slug);
}

