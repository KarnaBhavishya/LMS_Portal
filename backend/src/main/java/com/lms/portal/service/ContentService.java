package com.lms.portal.service;

import com.lms.portal.model.StudyMaterial;
import com.lms.portal.model.Subject;
import com.lms.portal.model.User;
import com.lms.portal.model.Video;
import com.lms.portal.model.UserProgress;
import com.lms.portal.repository.StudyMaterialRepository;
import com.lms.portal.repository.SubjectRepository;
import com.lms.portal.repository.UserRepository;
import com.lms.portal.repository.VideoRepository;
import com.lms.portal.repository.UserProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ContentService {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private StudyMaterialRepository studyMaterialRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserProgressRepository userProgressRepository;

    // Videos
    public List<Video> getVideosBySubject(Long subjectId) {
        return videoRepository.findBySubjectId(subjectId);
    }

    public Video addVideo(Long subjectId, String title, String description, String videoUrl, Integer durationSeconds) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        Video video = new Video(subject, title, description, videoUrl, durationSeconds);
        return videoRepository.save(video);
    }

    public void deleteVideo(Long id) {
        videoRepository.deleteById(id);
    }

    // Study Materials
    public List<StudyMaterial> getMaterialsBySubject(Long subjectId) {
        return studyMaterialRepository.findBySubjectId(subjectId);
    }

    public StudyMaterial addMaterial(Long subjectId, String title, String description, String fileUrl, String fileType) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));
        StudyMaterial material = new StudyMaterial(subject, title, description, fileUrl, fileType);
        return studyMaterialRepository.save(material);
    }

    public void deleteMaterial(Long id) {
        studyMaterialRepository.deleteById(id);
    }

    // Student Progress Tracking
    public UserProgress updateProgress(Long studentId, Long videoId, Boolean completed) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));
        Video video = videoRepository.findById(videoId)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        Optional<UserProgress> optionalProgress = userProgressRepository.findByStudentIdAndVideoId(studentId, videoId);
        UserProgress progress;
        if (optionalProgress.isPresent()) {
            progress = optionalProgress.get();
            progress.setCompleted(completed);
        } else {
            progress = new UserProgress(student, video, completed);
        }

        return userProgressRepository.save(progress);
    }

    public List<UserProgress> getProgressByStudentAndSubject(Long studentId, Long subjectId) {
        return userProgressRepository.findByStudentIdAndVideoSubjectId(studentId, subjectId);
    }
}
