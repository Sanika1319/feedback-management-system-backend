package com.example.demo.controller;

import com.example.demo.entity.Feedback;
import com.example.demo.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/feedback")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AdminController {
    @Autowired
    private FeedbackRepository feedbackRepository;


    @GetMapping("/get")
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedbackById(
            @PathVariable Long id) {

        Feedback feedback = feedbackRepository
                .findById(id)
                .orElse(null);

        if (feedback == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Feedback not found");
        }

        return ResponseEntity.ok(feedback);
    }


    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable Long id,
            @RequestBody Feedback updatedFeedback) {

        Feedback feedback = feedbackRepository
                .findById(id)
                .orElse(null);

        if (feedback == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Feedback not found");
        }

        feedback.setSubject(updatedFeedback.getSubject());
        feedback.setMessage(updatedFeedback.getMessage());

        return ResponseEntity.ok(
                feedbackRepository.save(feedback));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(
            @PathVariable Long id) {

        Feedback feedback = feedbackRepository
                .findById(id)
                .orElse(null);

        if (feedback == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Feedback not found");
        }

        feedbackRepository.delete(feedback);

        return ResponseEntity.ok(
                "Feedback deleted successfully");
    }
}
