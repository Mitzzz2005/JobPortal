package com.jobportal.service;

import com.jobportal.dto.ResumeAnalysisResult;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ResumeAnalysisService {

    public ResumeAnalysisResult analyzeResume(MultipartFile file, String jobSkillsStr) throws IOException {
        String resumeText = extractTextFromPDF(file);
        
        List<String> jobSkills = extractSkills(jobSkillsStr);
        List<String> resumeKeywords = extractKeywords(resumeText);
        
        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();
        
        for (String skill : jobSkills) {
            String skillLower = skill.toLowerCase();
            // simple substring check for keywords
            boolean found = false;
            for (String keyword : resumeKeywords) {
                if (keyword.contains(skillLower) || skillLower.contains(keyword)) {
                    found = true;
                    break;
                }
            }
            
            // Or just check if the whole resume text contains the skill word
            if (!found && resumeText.toLowerCase().contains(skillLower)) {
                found = true;
            }

            if (found) {
                matchedSkills.add(skill);
            } else {
                missingSkills.add(skill);
            }
        }
        
        int matchScore = 0;
        if (!jobSkills.isEmpty()) {
            matchScore = (int) (((double) matchedSkills.size() / jobSkills.size()) * 100);
        }
        
        return new ResumeAnalysisResult(matchScore, matchedSkills, missingSkills);
    }

    private String extractTextFromPDF(MultipartFile file) throws IOException {
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private List<String> extractSkills(String skillsStr) {
        List<String> skills = new ArrayList<>();
        if (skillsStr != null && !skillsStr.trim().isEmpty()) {
            String[] parts = skillsStr.split(",");
            for (String p : parts) {
                if (!p.trim().isEmpty()) {
                    skills.add(p.trim());
                }
            }
        }
        return skills;
    }

    private List<String> extractKeywords(String text) {
        // A simple tokenization by splitting on non-word characters
        String[] words = text.toLowerCase().split("\\W+");
        List<String> keywords = new ArrayList<>();
        for (String w : words) {
            if (w.length() > 1) { // ignore single letters
                keywords.add(w);
            }
        }
        return keywords;
    }
}
