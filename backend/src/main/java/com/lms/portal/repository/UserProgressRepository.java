package com.lms.portal.repository;

import com.lms.portal.model.UserProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserProgressRepository extends JpaRepository<UserProgress, Long> {
    List<UserProgress> findByStudentId(Long studentId);
    List<UserProgress> findByStudentIdAndVideoSubjectId(Long studentId, Long subjectId);
    Optional<UserProgress> findByStudentIdAndVideoId(Long studentId, Long videoId);
}
