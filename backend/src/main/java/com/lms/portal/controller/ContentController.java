package com.lms.portal.controller;

import com.lms.portal.dto.ApiResponse;
import com.lms.portal.model.StudyMaterial;
import com.lms.portal.model.Video;
import com.lms.portal.model.UserProgress;
import com.lms.portal.service.ContentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/content")
public class ContentController {

    @Autowired
    private ContentService contentService;

    // Videos
    @GetMapping("/subjects/{subjectId}/videos")
    public ResponseEntity<List<Video>> getVideosBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(contentService.getVideosBySubject(subjectId));
    }

    @PostMapping("/subjects/{subjectId}/videos")
    public ResponseEntity<Video> addVideo(@PathVariable Long subjectId, @RequestBody Map<String, Object> payload) {
        String title = (String) payload.get("title");
        String description = (String) payload.get("description");
        String videoUrl = (String) payload.get("videoUrl");
        Number durationNum = (Number) payload.get("durationSeconds");
        Integer duration = durationNum != null ? durationNum.intValue() : 0;

        return ResponseEntity.ok(contentService.addVideo(subjectId, title, description, videoUrl, duration));
    }

    @DeleteMapping("/videos/{id}")
    public ResponseEntity<?> deleteVideo(@PathVariable Long id) {
        contentService.deleteVideo(id);
        return ResponseEntity.ok(new ApiResponse(true, "Video deleted successfully"));
    }

    // Study Materials
    @GetMapping("/subjects/{subjectId}/materials")
    public ResponseEntity<List<StudyMaterial>> getMaterialsBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(contentService.getMaterialsBySubject(subjectId));
    }

    @PostMapping("/subjects/{subjectId}/materials")
    public ResponseEntity<StudyMaterial> addMaterial(@PathVariable Long subjectId, @RequestBody Map<String, Object> payload) {
        String title = (String) payload.get("title");
        String description = (String) payload.get("description");
        String fileUrl = (String) payload.get("fileUrl");
        String fileType = (String) payload.get("fileType");

        return ResponseEntity.ok(contentService.addMaterial(subjectId, title, description, fileUrl, fileType));
    }

    @DeleteMapping("/materials/{id}")
    public ResponseEntity<?> deleteMaterial(@PathVariable Long id) {
        contentService.deleteMaterial(id);
        return ResponseEntity.ok(new ApiResponse(true, "Study material deleted successfully"));
    }

    // Student Progress Tracking
    @PostMapping("/progress")
    public ResponseEntity<UserProgress> updateProgress(@RequestBody Map<String, Object> payload) {
        Number studentIdNum = (Number) payload.get("studentId");
        Number videoIdNum = (Number) payload.get("videoId");
        Boolean completed = (Boolean) payload.get("completed");

        if (studentIdNum == null || videoIdNum == null || completed == null) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(contentService.updateProgress(studentIdNum.longValue(), videoIdNum.longValue(), completed));
    }

    @GetMapping("/progress/student/{studentId}/subject/{subjectId}")
    public ResponseEntity<List<UserProgress>> getProgressByStudentAndSubject(
            @PathVariable Long studentId, @PathVariable Long subjectId) {
        return ResponseEntity.ok(contentService.getProgressByStudentAndSubject(studentId, subjectId));
    }
}
