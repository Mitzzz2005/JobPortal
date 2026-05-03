package com.jobportal.controller;

import com.jobportal.dto.ResumeAnalysisResult;
import com.jobportal.model.Job;
import com.jobportal.service.JobService;
import com.jobportal.service.ResumeAnalysisService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Controller
public class ResumeAnalyzerController {

    private final JobService jobService;
    private final ResumeAnalysisService analysisService;

    public ResumeAnalyzerController(JobService jobService, ResumeAnalysisService analysisService) {
        this.jobService = jobService;
        this.analysisService = analysisService;
    }

    // Serve the dedicated page
    @GetMapping("/student/resume-analyzer")
    public String showAnalyzerPage(Model model) {
        List<Job> activeJobs = jobService.getAllActiveJobs();
        model.addAttribute("jobs", activeJobs);
        return "resume-analyzer";
    }

    // REST API Endpoint
    @PostMapping("/api/resume/analyze")
    @ResponseBody
    public ResponseEntity<?> analyzeResume(@RequestParam("file") MultipartFile file,
                                           @RequestParam("jobId") Long jobId) {
        if (file.isEmpty() || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Please upload a valid PDF resume.");
        }

        Optional<Job> jobOpt = jobService.findById(jobId);
        if (jobOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found.");
        }

        Job job = jobOpt.get();
        String jobSkills = job.getSkills();

        if (jobSkills == null || jobSkills.trim().isEmpty()) {
            return ResponseEntity.ok(new ResumeAnalysisResult(100, List.of(), List.of()));
        }

        try {
            ResumeAnalysisResult result = analysisService.analyzeResume(file, jobSkills);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error parsing PDF file.");
        }
    }
}
