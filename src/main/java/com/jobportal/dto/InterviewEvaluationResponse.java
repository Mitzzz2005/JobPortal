package com.jobportal.dto;

import java.util.List;

public class InterviewEvaluationResponse {
    private int score;
    private String feedback;
    private List<String> missingKeywords;

    public InterviewEvaluationResponse() {}

    public InterviewEvaluationResponse(int score, String feedback, List<String> missingKeywords) {
        this.score = score;
        this.feedback = feedback;
        this.missingKeywords = missingKeywords;
    }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public List<String> getMissingKeywords() { return missingKeywords; }
    public void setMissingKeywords(List<String> missingKeywords) { this.missingKeywords = missingKeywords; }
}
