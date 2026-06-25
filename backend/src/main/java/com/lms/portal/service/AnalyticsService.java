package com.lms.portal.service;

import com.lms.portal.model.*;
import com.lms.portal.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AnalyticsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private QuizSubmissionRepository submissionRepository;

    @Autowired
    private UserProgressRepository userProgressRepository;

    // Admin Stats
    public Map<String, Object> getAdminStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalStudents", userRepository.findByRole("STUDENT").size());
        stats.put("totalLecturers", userRepository.findByRole("LECTURER").size());
        stats.put("totalSubjects", subjectRepository.count());
        long totalSubmissions = submissionRepository.count();
        stats.put("totalSubmissions", totalSubmissions);
        stats.put("activeSessions", 87); // Static placeholder
        return stats;
    }

    // Lecturer Stats
    public Map<String, Object> getLecturerStats(Long lecturerId) {
        Map<String, Object> stats = new HashMap<>();
        List<Subject> subjects = subjectRepository.findByLecturerId(lecturerId);
        stats.put("totalSubjects", subjects.size());

        int totalStudentsEnrolled = 0;
        List<Map<String, Object>> subjectStats = new ArrayList<>();

        for (Subject subject : subjects) {
            Map<String, Object> sStat = new HashMap<>();
            sStat.put("subjectId", subject.getId());
            sStat.put("subjectName", subject.getName());
            sStat.put("subjectCode", subject.getCode());
            
            List<Enrollment> enrollments = enrollmentRepository.findBySubjectId(subject.getId());
            sStat.put("enrolledStudents", enrollments.size());
            totalStudentsEnrolled += enrollments.size();

            // Avg Quiz Score — iterate over each enrolled student's submissions only
            double avgScore = 0;
            int totalSubmissions = 0;
            for (Enrollment e : enrollments) {
                List<QuizSubmission> studentSubs = submissionRepository
                        .findByStudentIdAndQuizSubjectId(e.getStudent().getId(), subject.getId());
                for (QuizSubmission qs : studentSubs) {
                    if (qs.getTotalQuestions() > 0) {
                        avgScore += (double) qs.getScore() / qs.getTotalQuestions() * 100;
                        totalSubmissions++;
                    }
                }
            }
            sStat.put("averageQuizScore", totalSubmissions > 0 ? Math.round(avgScore / totalSubmissions) : 0);
            subjectStats.add(sStat);
        }

        stats.put("totalStudentsEnrolled", totalStudentsEnrolled);
        stats.put("subjectDetails", subjectStats);
        return stats;
    }

    // Student Stats
    public Map<String, Object> getStudentStats(Long studentId) {
        Map<String, Object> stats = new HashMap<>();
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        stats.put("enrolledSubjectsCount", enrollments.size());

        List<Map<String, Object>> subjectProgressList = new ArrayList<>();
        double totalCompletionSum = 0;

        for (Enrollment enrollment : enrollments) {
            Subject subject = enrollment.getSubject();
            Map<String, Object> progressMap = new HashMap<>();
            progressMap.put("subjectId", subject.getId());
            progressMap.put("subjectName", subject.getName());
            progressMap.put("subjectCode", subject.getCode());

            // Get total videos in this subject
            List<Video> videos = videoRepository.findBySubjectId(subject.getId());
            int totalVideos = videos.size();

            // Get completed videos by this student
            List<UserProgress> userProgresses = userProgressRepository.findByStudentIdAndVideoSubjectId(studentId, subject.getId());
            long completedVideos = userProgresses.stream().filter(UserProgress::getCompleted).count();

            double completionRate = 0;
            if (totalVideos > 0) {
                completionRate = ((double) completedVideos / totalVideos) * 100;
            }

            progressMap.put("totalVideos", totalVideos);
            progressMap.put("completedVideos", completedVideos);
            progressMap.put("completionRate", Math.round(completionRate));

            // Fetch average quiz score for this subject
            List<QuizSubmission> submissions = submissionRepository.findByStudentIdAndQuizSubjectId(studentId, subject.getId());
            double totalScore = 0;
            int submissionCount = 0;
            for (QuizSubmission sub : submissions) {
                if (sub.getTotalQuestions() > 0) {
                    totalScore += ((double) sub.getScore() / sub.getTotalQuestions()) * 100;
                    submissionCount++;
                }
            }
            progressMap.put("quizAverage", submissionCount > 0 ? Math.round(totalScore / submissionCount) : 0);

            subjectProgressList.add(progressMap);
            totalCompletionSum += completionRate;
        }

        stats.put("subjectProgress", subjectProgressList);
        stats.put("overallCompletionRate", enrollments.size() > 0 ? Math.round(totalCompletionSum / enrollments.size()) : 0);

        // Fetch recent quiz submissions
        List<QuizSubmission> recentSubmissions = submissionRepository.findByStudentId(studentId);
        List<Map<String, Object>> quizSummary = new ArrayList<>();
        for (QuizSubmission sub : recentSubmissions) {
            Map<String, Object> qMap = new HashMap<>();
            qMap.put("quizTitle", sub.getQuiz().getTitle());
            qMap.put("subjectName", sub.getQuiz().getSubject().getName());
            qMap.put("score", sub.getScore());
            qMap.put("total", sub.getTotalQuestions());
            qMap.put("date", sub.getSubmittedAt());
            quizSummary.add(qMap);
        }
        stats.put("quizSubmissions", quizSummary);

        return stats;
    }
}
