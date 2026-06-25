package com.lms.portal.controller;

import com.lms.portal.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/admin")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        return ResponseEntity.ok(analyticsService.getAdminStats());
    }

    @GetMapping("/lecturer/{lecturerId}")
    public ResponseEntity<Map<String, Object>> getLecturerStats(@PathVariable Long lecturerId) {
        return ResponseEntity.ok(analyticsService.getLecturerStats(lecturerId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<Map<String, Object>> getStudentStats(@PathVariable Long studentId) {
        return ResponseEntity.ok(analyticsService.getStudentStats(studentId));
    }
}
