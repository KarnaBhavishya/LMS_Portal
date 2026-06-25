package com.lms.portal.service;

import com.lms.portal.model.Enrollment;
import com.lms.portal.model.Subject;
import com.lms.portal.model.User;
import com.lms.portal.repository.EnrollmentRepository;
import com.lms.portal.repository.SubjectRepository;
import com.lms.portal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    public List<Subject> getAllSubjects() {
        return subjectRepository.findAll();
    }

    public Optional<Subject> getSubjectById(Long id) {
        return subjectRepository.findById(id);
    }

    public List<Subject> getSubjectsByLecturer(Long lecturerId) {
        return subjectRepository.findByLecturerId(lecturerId);
    }

    public Subject createSubject(String code, String name, String description, Long lecturerId) {
        User lecturer = null;
        if (lecturerId != null) {
            lecturer = userRepository.findById(lecturerId)
                    .orElseThrow(() -> new RuntimeException("Lecturer not found"));
        }
        Subject subject = new Subject(code, name, description, lecturer);
        return subjectRepository.save(subject);
    }

    public Subject updateSubject(Long id, String name, String description, Long lecturerId) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        subject.setName(name);
        subject.setDescription(description);
        if (lecturerId != null) {
            User lecturer = userRepository.findById(lecturerId)
                    .orElseThrow(() -> new RuntimeException("Lecturer not found"));
            subject.setLecturer(lecturer);
        } else {
            subject.setLecturer(null);
        }
        return subjectRepository.save(subject);
    }

    public void deleteSubject(Long id) {
        subjectRepository.deleteById(id);
    }

    public Enrollment enrollStudent(Long studentId, Long subjectId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        
        if (enrollmentRepository.existsByStudentIdAndSubjectId(studentId, subjectId)) {
            throw new RuntimeException("Student is already enrolled in this subject");
        }

        Enrollment enrollment = new Enrollment(student, subject);
        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public void unenrollStudent(Long studentId, Long subjectId) {
        enrollmentRepository.deleteByStudentIdAndSubjectId(studentId, subjectId);
    }

    public List<Subject> getEnrolledSubjects(Long studentId) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        return enrollments.stream().map(Enrollment::getSubject).collect(Collectors.toList());
    }

    public List<User> getEnrolledStudents(Long subjectId) {
        List<Enrollment> enrollments = enrollmentRepository.findBySubjectId(subjectId);
        return enrollments.stream().map(Enrollment::getStudent).collect(Collectors.toList());
    }
}
