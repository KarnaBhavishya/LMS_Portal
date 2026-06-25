package com.lms.portal.repository;

import com.lms.portal.model.QuizSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findByStudentId(Long studentId);
    List<QuizSubmission> findByQuizId(Long quizId);
    List<QuizSubmission> findByStudentIdAndQuizSubjectId(Long studentId, Long subjectId);
    Optional<QuizSubmission> findByStudentIdAndQuizId(Long studentId, Long quizId);
}
