package com.jobportal.dto;

import java.util.List;

public class ResumeAnalysisResult {
    private int matchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;

    public ResumeAnalysisResult() {}

    public ResumeAnalysisResult(int matchScore, List<String> matchedSkills, List<String> missingSkills) {
        this.matchScore = matchScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
    }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }
}
