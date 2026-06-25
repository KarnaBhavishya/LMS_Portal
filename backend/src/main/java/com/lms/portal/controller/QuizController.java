package com.lms.portal.controller;

import com.lms.portal.dto.ApiResponse;
import com.lms.portal.dto.QuizSubmissionRequest;
import com.lms.portal.model.Question;
import com.lms.portal.model.Quiz;
import com.lms.portal.model.QuizSubmission;
import com.lms.portal.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    @Autowired
    private QuizService quizService;

    @GetMapping("/subjects/{subjectId}")
    public ResponseEntity<List<Quiz>> getQuizzesBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(quizService.getQuizzesBySubject(subjectId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Quiz> getQuizById(@PathVariable Long id) {
        return quizService.getQuizById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/subjects/{subjectId}")
    public ResponseEntity<Quiz> createQuiz(@PathVariable Long subjectId, @RequestBody Map<String, Object> payload) {
        String title = (String) payload.get("title");
        Number timeLimitNum = (Number) payload.get("timeLimitMinutes");
        Integer timeLimit = timeLimitNum != null ? timeLimitNum.intValue() : 0;

        return ResponseEntity.ok(quizService.createQuiz(subjectId, title, timeLimit));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<List<Question>> getQuestionsByQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuestionsByQuiz(id));
    }

    @PostMapping("/{id}/questions")
    public ResponseEntity<Question> addQuestion(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        String questionText = (String) payload.get("questionText");
        String optionA = (String) payload.get("optionA");
        String optionB = (String) payload.get("optionB");
        String optionC = (String) payload.get("optionC");
        String optionD = (String) payload.get("optionD");
        String correctOption = (String) payload.get("correctOption");
        Number pointsNum = (Number) payload.get("points");
        Integer points = pointsNum != null ? pointsNum.intValue() : 1;

        return ResponseEntity.ok(quizService.addQuestion(
                id, questionText, optionA, optionB, optionC, optionD, correctOption, points
        ));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<?> submitQuiz(
            @PathVariable Long id, 
            @RequestParam Long studentId, 
            @RequestBody QuizSubmissionRequest request) {
        try {
            QuizSubmission submission = quizService.submitQuiz(id, studentId, request);
            return ResponseEntity.ok(submission);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }

    @GetMapping("/submissions/student/{studentId}")
    public ResponseEntity<List<QuizSubmission>> getSubmissionsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(quizService.getSubmissionsByStudent(studentId));
    }

    @GetMapping("/submissions/student/{studentId}/subject/{subjectId}")
    public ResponseEntity<List<QuizSubmission>> getSubmissionsByStudentAndSubject(
            @PathVariable Long studentId, @PathVariable Long subjectId) {
        return ResponseEntity.ok(quizService.getSubmissionsByStudentAndSubject(studentId, subjectId));
    }

    @GetMapping("/{id}/submissions")
    public ResponseEntity<List<QuizSubmission>> getSubmissionsByQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getSubmissionsByQuiz(id));
    }
}
