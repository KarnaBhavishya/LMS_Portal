package com.lms.portal.service;

import com.lms.portal.dto.QuizSubmissionRequest;
import com.lms.portal.model.Question;
import com.lms.portal.model.Quiz;
import com.lms.portal.model.QuizSubmission;
import com.lms.portal.model.Subject;
import com.lms.portal.model.User;
import com.lms.portal.repository.QuestionRepository;
import com.lms.portal.repository.QuizRepository;
import com.lms.portal.repository.QuizSubmissionRepository;
import com.lms.portal.repository.SubjectRepository;
import com.lms.portal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private QuizSubmissionRepository submissionRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Quiz> getQuizzesBySubject(Long subjectId) {
        return quizRepository.findBySubjectId(subjectId);
    }

    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }

    public Quiz createQuiz(Long subjectId, String title, Integer timeLimitMinutes) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        Quiz quiz = new Quiz(subject, title, timeLimitMinutes);
        return quizRepository.save(quiz);
    }

    public Question addQuestion(Long quizId, String questionText, String optionA, String optionB, String optionC, String optionD, String correctOption, Integer points) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        Question question = new Question(quiz, questionText, optionA, optionB, optionC, optionD, correctOption, points);
        return questionRepository.save(question);
    }

    public List<Question> getQuestionsByQuiz(Long quizId) {
        return questionRepository.findByQuizId(quizId);
    }

    public QuizSubmission submitQuiz(Long quizId, Long studentId, QuizSubmissionRequest request) {
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        List<Question> questions = questionRepository.findByQuizId(quizId);
        int score = 0;
        int totalQuestions = questions.size();

        for (Question q : questions) {
            Optional<QuizSubmissionRequest.Answer> studentAnswerOpt = request.getAnswers().stream()
                    .filter(ans -> ans.getQuestionId().equals(q.getId()))
                    .findFirst();

            if (studentAnswerOpt.isPresent()) {
                if (q.getCorrectOption().equalsIgnoreCase(studentAnswerOpt.get().getSelectedOption())) {
                    score += q.getPoints();
                }
            }
        }

        // Save submission
        QuizSubmission submission = new QuizSubmission(quiz, student, score, totalQuestions);
        return submissionRepository.save(submission);
    }

    public List<QuizSubmission> getSubmissionsByStudent(Long studentId) {
        return submissionRepository.findByStudentId(studentId);
    }

    public List<QuizSubmission> getSubmissionsByQuiz(Long quizId) {
        return submissionRepository.findByQuizId(quizId);
    }

    public List<QuizSubmission> getSubmissionsByStudentAndSubject(Long studentId, Long subjectId) {
        return submissionRepository.findByStudentIdAndQuizSubjectId(studentId, subjectId);
    }
}
