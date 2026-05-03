package com.jobportal.dto;

import java.util.List;

public class JobMatchResponse {
    private int matchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private int matchedCount;
    private int totalRequired;

    public JobMatchResponse() {}

    public JobMatchResponse(int matchScore, List<String> matchedSkills, List<String> missingSkills, int matchedCount, int totalRequired) {
        this.matchScore = matchScore;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
        this.matchedCount = matchedCount;
        this.totalRequired = totalRequired;
    }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public int getMatchedCount() { return matchedCount; }
    public void setMatchedCount(int matchedCount) { this.matchedCount = matchedCount; }

    public int getTotalRequired() { return totalRequired; }
    public void setTotalRequired(int totalRequired) { this.totalRequired = totalRequired; }
}
