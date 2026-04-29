package com.jobportal.controller;

import com.jobportal.dto.ApplyJobDto;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import java.security.Principal;

@Controller
public class PublicJobController {

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final UserService userService;

    public PublicJobController(JobService jobService, ApplicationService applicationService, UserService userService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/jobs/location/{city}")
    public String jobsByLocation(@PathVariable String city, Model model) {
        model.addAttribute("cityName", city);
        model.addAttribute("jobs", jobService.searchByLocation(city));
        return "location-jobs";
    }

    @GetMapping("/about")
    public String aboutUs() {
        return "about";
    }

    @GetMapping("/jobs/apply/{jobId}")
    public String showApplyForm(@PathVariable Long jobId, Model model, Principal principal) {
        Job job = jobService.findById(jobId).orElse(null);
        if (job == null) {
            return "redirect:/";
        }
        ApplyJobDto dto = new ApplyJobDto();
        if (principal != null) {
            User user = userService.findByEmail(principal.getName()).orElse(null);
            if (user != null) {
                dto.setApplicantName(user.getName());
                dto.setEmail(user.getEmail());
                dto.setPhone(user.getPhone());
            }
        }
        model.addAttribute("job", job);
        model.addAttribute("applyDto", dto);
        return "apply-job";
    }

    @PostMapping("/jobs/apply/{jobId}")
    public String submitApplication(@PathVariable Long jobId, 
                                    @ModelAttribute("applyDto") ApplyJobDto dto,
                                    Principal principal,
                                    Model model) {
        Job job = jobService.findById(jobId).orElse(null);
        User user = null;
        if (principal != null) {
            user = userService.findByEmail(principal.getName()).orElse(null);
        }
        
        try {
            String resumeFilename = null;
            MultipartFile file = dto.getResumeFile();
            if (file != null && !file.isEmpty()) {
                String uploadDir = "uploads/";
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                resumeFilename = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                Path filePath = uploadPath.resolve(resumeFilename);
                Files.copy(file.getInputStream(), filePath);
            }
            
            applicationService.applyDetailed(user, job, dto, resumeFilename);
            return "redirect:/jobs/apply/" + jobId + "?success";
        } catch (Exception e) {
            model.addAttribute("job", job);
            model.addAttribute("applyDto", dto);
            model.addAttribute("error", e.getMessage());
            return "apply-job";
        }
    }
}
