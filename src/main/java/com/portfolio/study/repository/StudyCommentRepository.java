package com.portfolio.study.repository;

import com.portfolio.study.entity.StudyCommentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudyCommentRepository extends JpaRepository<StudyCommentEntity, Long> {
    List<StudyCommentEntity> findByPostIdOrderByCreatedAtAsc(Long postId);

    Optional<StudyCommentEntity> findByIdAndPostId(Long id, Long postId);
}

