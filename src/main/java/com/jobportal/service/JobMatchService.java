package com.jobportal.service;

import com.jobportal.dto.JobMatchResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class JobMatchService {

    public List<String> parseSkills(String skillsStr) {
        List<String> parsed = new ArrayList<>();
        if (skillsStr == null || skillsStr.trim().isEmpty()) {
            return parsed;
        }
        
        String[] parts = skillsStr.split(",");
        for (String p : parts) {
            String trimmed = p.trim().toLowerCase();
            if (!trimmed.isEmpty()) {
                parsed.add(trimmed);
            }
        }
        return parsed;
    }

    public JobMatchResponse calculateMatch(String jobSkillsStr, String userSkillsStr) {
        List<String> jobSkills = parseSkills(jobSkillsStr);
        List<String> userSkills = parseSkills(userSkillsStr);

        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();

        for (String jSkill : jobSkills) {
            boolean found = false;
            for (String uSkill : userSkills) {
                if (uSkill.contains(jSkill) || jSkill.contains(uSkill)) {
                    found = true;
                    break;
                }
            }
            if (found) {
                // Return original case ideally, but lowercase is fine
                matchedSkills.add(jSkill);
            } else {
                missingSkills.add(jSkill);
            }
        }

        int totalRequired = jobSkills.size();
        int matchedCount = matchedSkills.size();
        int matchScore = 0;
        
        if (totalRequired > 0) {
            matchScore = (int) (((double) matchedCount / totalRequired) * 100);
        } else {
            // If job requires no skills, it's a 100% match
            matchScore = 100;
        }

        return new JobMatchResponse(matchScore, matchedSkills, missingSkills, matchedCount, totalRequired);
    }
}
