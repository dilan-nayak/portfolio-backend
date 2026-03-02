package com.portfolio.blog.repository;

import com.portfolio.blog.entity.BlogCommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BlogCommentRepository extends JpaRepository<BlogCommentEntity, Long> {
    List<BlogCommentEntity> findByPostIdOrderByCreatedAtAsc(Long postId);

    Optional<BlogCommentEntity> findByIdAndPostId(Long id, Long postId);
}

