package com.example.demo.controller;

import com.example.demo.entity.Feedback;
import com.example.demo.entity.User;
import com.example.demo.repository.FeedbackRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Optional;

@RestController
@RequestMapping("/feedback")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class FeedbackController {
    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private UserRepository userRepository;

    // View existing feedback
    @GetMapping
    public ResponseEntity<?> getFeedback(Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Feedback> feedback =
                feedbackRepository.findByUser(user);

        if (feedback.isPresent()) {
            return ResponseEntity.ok(feedback.get());
        }

        return ResponseEntity.ok("No feedback submitted yet");
    }

    // Add feedback
    @PostMapping("/add")
    public ResponseEntity<?> addFeedback(
            @RequestBody Feedback feedback,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Optional<Feedback> existing =
                feedbackRepository.findByUser(user);

        if (existing.isPresent()) {
            return ResponseEntity.badRequest()
                    .body("Feedback already submitted. Use PUT to update.");
        }

        feedback.setUser(user);
        feedback.setCreatedDate(LocalDate.now());

        return ResponseEntity.ok(
                feedbackRepository.save(feedback));
    }

    // Update feedback
    @PutMapping("/update")
    public ResponseEntity<?> updateFeedback(
            @RequestBody Feedback updatedFeedback,
            Authentication authentication) {

        String email = authentication.getName();

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Feedback feedback = feedbackRepository
                .findByUser(user)
                .orElseThrow(() ->
                        new RuntimeException("Feedback not found"));

        feedback.setSubject(updatedFeedback.getSubject());
        feedback.setMessage(updatedFeedback.getMessage());

        return ResponseEntity.ok(
                feedbackRepository.save(feedback));
    }
}
