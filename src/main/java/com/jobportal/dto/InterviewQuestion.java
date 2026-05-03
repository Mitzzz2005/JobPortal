package com.jobportal.dto;

import java.util.List;

public class InterviewQuestion {
    private int id;
    private String role;
    private String question;
    private List<String> keywords;

    public InterviewQuestion() {}

    public InterviewQuestion(int id, String role, String question, List<String> keywords) {
        this.id = id;
        this.role = role;
        this.question = question;
        this.keywords = keywords;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    
    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
}
