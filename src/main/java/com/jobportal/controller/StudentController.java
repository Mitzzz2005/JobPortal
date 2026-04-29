package com.jobportal.controller;

import com.jobportal.model.Application;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public StudentController(UserService userService, JobService jobService, ApplicationService applicationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("user", user);
        
        List<Application> applications = applicationService.findByUser(user);
        model.addAttribute("applications", applications);
        model.addAttribute("appliedCount", applications.size());
        
        return "student-dashboard";
    }

    @PostMapping("/profile")
    public String updateProfile(Authentication authentication, 
                              @RequestParam String name, 
                              @RequestParam String phone,
                              @RequestParam String skills,
                              @RequestParam String location,
                              @RequestParam String bio,
                              RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        userService.updateProfile(user, name, phone, skills, location, bio);
        redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        return "redirect:/student/dashboard";
    }

    @PostMapping("/upload-resume")
    public String uploadResume(Authentication authentication, 
                             @RequestParam("file") MultipartFile file,
                             RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to upload.");
            return "redirect:/student/dashboard";
        }

        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            
            // Create uploads directory if not exists
            String uploadDir = "uploads/";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFileName = file.getOriginalFilename();
            String fileExtension = originalFileName != null ? originalFileName.substring(originalFileName.lastIndexOf(".")) : "";
            String fileName = "resume_" + user.getId() + "_" + System.currentTimeMillis() + fileExtension;
            
            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath);

            userService.updateResumePath(user, fileName);
            redirectAttributes.addFlashAttribute("success", "Resume uploaded successfully!");
            
        } catch (IOException e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Could not upload the file: " + e.getMessage());
        }

        return "redirect:/student/dashboard";
    }

    @GetMapping("/jobs")
    public String listJobs(@RequestParam(required = false) String location,
                         @RequestParam(required = false) String skills,
                         @RequestParam(required = false) String keyword,
                         Model model) {
        List<Job> jobs;
        
        if (keyword != null && !keyword.isEmpty()) {
            jobs = jobService.searchByKeyword(keyword);
        } else if ((location != null && !location.isEmpty()) || (skills != null && !skills.isEmpty())) {
            jobs = jobService.filterJobs(location, skills);
        } else {
            jobs = jobService.getAllActiveJobs();
        }
        
        model.addAttribute("jobs", jobs);
        model.addAttribute("location", location);
        model.addAttribute("skills", skills);
        model.addAttribute("keyword", keyword);
        return "job-list";
    }

    @PostMapping("/jobs/apply/{id}")
    public String applyForJob(@PathVariable Long id, 
                            @RequestParam String coverLetter,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            Job job = jobService.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
            
            applicationService.apply(user, job, coverLetter);
            redirectAttributes.addFlashAttribute("success", "Successfully applied for " + job.getTitle());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/student/jobs";
    }
    
    @GetMapping("/applications")
    public String viewApplications(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        List<Application> applications = applicationService.findByUser(user);
        model.addAttribute("applications", applications);
        return "application-status";
    }
}
