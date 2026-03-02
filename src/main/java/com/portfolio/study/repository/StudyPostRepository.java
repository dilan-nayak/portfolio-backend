package com.portfolio.study.repository;

import com.portfolio.study.entity.StudyPostEntity;
import com.portfolio.study.entity.StudyPostStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudyPostRepository extends JpaRepository<StudyPostEntity, Long> {
    List<StudyPostEntity> findAllByOrderByUpdatedAtDesc();

    List<StudyPostEntity> findAllByStatusOrderByPublishedAtDesc(StudyPostStatus status);

    Optional<StudyPostEntity> findByIdAndStatus(Long id, StudyPostStatus status);

    boolean existsBySlug(String slug);
}

