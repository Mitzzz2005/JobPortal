package com.jobportal.controller;

import com.jobportal.dto.JobMatchResponse;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.service.JobMatchService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/jobs")
public class JobMatchController {

    private final JobService jobService;
    private final JobMatchService jobMatchService;
    private final UserService userService;

    public JobMatchController(JobService jobService, JobMatchService jobMatchService, UserService userService) {
        this.jobService = jobService;
        this.jobMatchService = jobMatchService;
        this.userService = userService;
    }

    @GetMapping("/{jobId}/match")
    public ResponseEntity<?> getJobMatchScore(@PathVariable Long jobId,
                                              @RequestParam(required = false) String userSkills) {
        Optional<Job> jobOpt = jobService.findById(jobId);
        if (jobOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found.");
        }

        Job job = jobOpt.get();
        String jobSkillsStr = job.getSkills();

        String finalUserSkills = userSkills;

        // If user didn't manually provide skills, try to fetch from logged in user
        if (finalUserSkills == null || finalUserSkills.trim().isEmpty()) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.isAuthenticated() && !authentication.getName().equals("anonymousUser")) {
                Optional<User> userOpt = userService.findByEmail(authentication.getName());
                if (userOpt.isPresent()) {
                    finalUserSkills = userOpt.get().getSkills();
                }
            }
        }

        // If still no skills found, they match 0
        if (finalUserSkills == null) {
            finalUserSkills = "";
        }

        JobMatchResponse response = jobMatchService.calculateMatch(jobSkillsStr, finalUserSkills);
        return ResponseEntity.ok(response);
    }
}
