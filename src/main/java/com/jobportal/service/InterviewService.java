package com.jobportal.service;

import com.jobportal.dto.InterviewEvaluationRequest;
import com.jobportal.dto.InterviewEvaluationResponse;
import com.jobportal.dto.InterviewQuestion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InterviewService {

    private final List<InterviewQuestion> allQuestions;

    public InterviewService() {
        allQuestions = new ArrayList<>();
        // Java Developer Questions
        allQuestions.add(new InterviewQuestion(1, "Java Developer", "What is the difference between an interface and an abstract class?", 
                List.of("multiple inheritance", "fields", "implementation", "default methods")));
        allQuestions.add(new InterviewQuestion(2, "Java Developer", "Explain the concept of Polymorphism in Java.", 
                List.of("overloading", "overriding", "many forms", "method")));
        allQuestions.add(new InterviewQuestion(3, "Java Developer", "How does Garbage Collection work in Java?", 
                List.of("memory", "unreferenced", "heap", "system.gc", "automatic")));

        // Frontend Developer Questions
        allQuestions.add(new InterviewQuestion(4, "Frontend Developer", "What is the difference between let, const, and var in JavaScript?", 
                List.of("scope", "block", "reassigned", "hoisting")));
        allQuestions.add(new InterviewQuestion(5, "Frontend Developer", "Explain the Virtual DOM in React.", 
                List.of("copy", "state", "diffing", "re-render", "performance")));
        
        // Data Analyst Questions
        allQuestions.add(new InterviewQuestion(6, "Data Analyst", "What is the difference between a LEFT JOIN and an INNER JOIN in SQL?", 
                List.of("all records", "matching", "null", "left table")));
        allQuestions.add(new InterviewQuestion(7, "Data Analyst", "Explain P-value in hypothesis testing.", 
                List.of("probability", "null hypothesis", "significance", "reject")));
    }

    public List<InterviewQuestion> getQuestionsByRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            return allQuestions;
        }
        return allQuestions.stream()
                .filter(q -> q.getRole().equalsIgnoreCase(role.trim()))
                .collect(Collectors.toList());
    }

    public List<String> getAvailableRoles() {
        return allQuestions.stream()
                .map(InterviewQuestion::getRole)
                .distinct()
                .collect(Collectors.toList());
    }

    public InterviewEvaluationResponse evaluateAnswer(InterviewEvaluationRequest request) {
        String answer = request.getAnswer();
        List<String> keywords = request.getKeywords();
        
        if (answer == null || answer.trim().isEmpty() || keywords == null || keywords.isEmpty()) {
            return new InterviewEvaluationResponse(0, "Please provide a valid answer.", new ArrayList<>());
        }

        String lowerAnswer = answer.toLowerCase();
        List<String> missingKeywords = new ArrayList<>();
        int matchedCount = 0;

        for (String keyword : keywords) {
            if (lowerAnswer.contains(keyword.toLowerCase())) {
                matchedCount++;
            } else {
                missingKeywords.add(keyword);
            }
        }

        String feedback;
        double percentage = (double) matchedCount / keywords.size();
        
        if (percentage == 1.0) {
            feedback = "Excellent answer! You hit all the key points.";
        } else if (percentage >= 0.5) {
            feedback = "Good answer, but you missed a few important concepts.";
        } else if (percentage > 0) {
            feedback = "You are on the right track, but your answer needs more depth.";
        } else {
            feedback = "Your answer seems completely off track. Try to focus on the core concepts.";
        }

        return new InterviewEvaluationResponse(matchedCount, feedback, missingKeywords);
    }
}
