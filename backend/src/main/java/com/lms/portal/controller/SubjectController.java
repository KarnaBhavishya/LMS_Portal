package com.lms.portal.controller;

import com.lms.portal.dto.ApiResponse;
import com.lms.portal.model.Enrollment;
import com.lms.portal.model.Subject;
import com.lms.portal.model.User;
import com.lms.portal.service.SubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/subjects")
public class SubjectController {

    @Autowired
    private SubjectService subjectService;

    @GetMapping
    public ResponseEntity<List<Subject>> getAllSubjects() {
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Subject> getSubjectById(@PathVariable Long id) {
        return subjectService.getSubjectById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/lecturer/{lecturerId}")
    public ResponseEntity<List<Subject>> getSubjectsByLecturer(@PathVariable Long lecturerId) {
        return ResponseEntity.ok(subjectService.getSubjectsByLecturer(lecturerId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Subject>> getEnrolledSubjects(@PathVariable Long studentId) {
        return ResponseEntity.ok(subjectService.getEnrolledSubjects(studentId));
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<User>> getEnrolledStudents(@PathVariable Long id) {
        return ResponseEntity.ok(subjectService.getEnrolledStudents(id));
    }

    @PostMapping
    public ResponseEntity<Subject> createSubject(@RequestBody Map<String, Object> payload) {
        String code = (String) payload.get("code");
        String name = (String) payload.get("name");
        String description = (String) payload.get("description");
        Number lecturerIdNum = (Number) payload.get("lecturerId");
        Long lecturerId = lecturerIdNum != null ? lecturerIdNum.longValue() : null;
        
        return ResponseEntity.ok(subjectService.createSubject(code, name, description, lecturerId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Subject> updateSubject(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        String name = (String) payload.get("name");
        String description = (String) payload.get("description");
        Number lecturerIdNum = (Number) payload.get("lecturerId");
        Long lecturerId = lecturerIdNum != null ? lecturerIdNum.longValue() : null;

        return ResponseEntity.ok(subjectService.updateSubject(id, name, description, lecturerId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.ok(new ApiResponse(true, "Subject deleted successfully"));
    }

    @PostMapping("/{id}/enroll")
    public ResponseEntity<?> enrollStudent(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Number studentIdNum = (Number) payload.get("studentId");
        if (studentIdNum == null) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "studentId is required"));
        }
        try {
            Enrollment enrollment = subjectService.enrollStudent(studentIdNum.longValue(), id);
            return ResponseEntity.ok(enrollment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @PostMapping("/{id}/unenroll")
    public ResponseEntity<?> unenrollStudent(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Number studentIdNum = (Number) payload.get("studentId");
        if (studentIdNum == null) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "studentId is required"));
        }
        subjectService.unenrollStudent(studentIdNum.longValue(), id);
        return ResponseEntity.ok(new ApiResponse(true, "Student unenrolled successfully"));
    }
}
