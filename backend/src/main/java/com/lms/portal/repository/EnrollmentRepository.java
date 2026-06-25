package com.lms.portal.repository;

import com.lms.portal.model.Enrollment;
import com.lms.portal.model.Subject;
import com.lms.portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findByStudent(User student);
    List<Enrollment> findByStudentId(Long studentId);
    List<Enrollment> findBySubject(Subject subject);
    List<Enrollment> findBySubjectId(Long subjectId);
    Optional<Enrollment> findByStudentIdAndSubjectId(Long studentId, Long subjectId);
    Boolean existsByStudentIdAndSubjectId(Long studentId, Long subjectId);
    void deleteByStudentIdAndSubjectId(Long studentId, Long subjectId);
}
