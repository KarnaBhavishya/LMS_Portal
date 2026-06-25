package com.lms.portal.repository;

import com.lms.portal.model.Subject;
import com.lms.portal.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByLecturer(User lecturer);
    List<Subject> findByLecturerId(Long lecturerId);
}
