package com.jobportal.controller;

import com.jobportal.dto.InterviewEvaluationRequest;
import com.jobportal.dto.InterviewEvaluationResponse;
import com.jobportal.dto.InterviewQuestion;
import com.jobportal.service.InterviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class InterviewController {

    private final InterviewService interviewService;

    public InterviewController(InterviewService interviewService) {
        this.interviewService = interviewService;
    }

    // UI Endpoint
    @GetMapping("/student/interview-practice")
    public String showInterviewPracticePage(Model model) {
        model.addAttribute("roles", interviewService.getAvailableRoles());
        return "interview-practice";
    }

    // API Endpoint for getting questions
    @GetMapping("/api/interview/questions")
    @ResponseBody
    public ResponseEntity<List<InterviewQuestion>> getQuestions(@RequestParam(required = false) String role) {
        return ResponseEntity.ok(interviewService.getQuestionsByRole(role));
    }

    // API Endpoint for evaluating answers
    @PostMapping("/api/interview/evaluate")
    @ResponseBody
    public ResponseEntity<InterviewEvaluationResponse> evaluateAnswer(@RequestBody InterviewEvaluationRequest request) {
        InterviewEvaluationResponse response = interviewService.evaluateAnswer(request);
        return ResponseEntity.ok(response);
    }
}
