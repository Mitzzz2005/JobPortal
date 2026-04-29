package com.jobportal.controller;

import com.jobportal.dto.JobDto;
import com.jobportal.model.Application;
import com.jobportal.model.ApplicationStatus;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/employer")
public class EmployerController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public EmployerController(UserService userService, JobService jobService, ApplicationService applicationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        model.addAttribute("user", user);
        
        List<Job> postedJobs = jobService.findByEmployer(user);
        model.addAttribute("jobs", postedJobs);
        model.addAttribute("jobCount", postedJobs.size());
        
        return "employer-dashboard";
    }

    @PostMapping("/jobs/post")
    public String postJob(@ModelAttribute JobDto jobDto, 
                         Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByEmail(authentication.getName()).orElseThrow();
            jobService.createJob(jobDto, user);
            redirectAttributes.addFlashAttribute("success", "Job posted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error posting job: " + e.getMessage());
        }
        return "redirect:/employer/dashboard";
    }

    @PostMapping("/jobs/toggle/{id}")
    public String toggleJobStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobService.toggleJobStatus(id);
            redirectAttributes.addFlashAttribute("success", "Job status updated.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/employer/dashboard";
    }

    @PostMapping("/jobs/delete/{id}")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobService.deleteJob(id);
            redirectAttributes.addFlashAttribute("success", "Job deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/employer/dashboard";
    }

    @GetMapping("/jobs/{id}/applicants")
    public String viewApplicants(@PathVariable Long id, 
                               Authentication authentication, 
                               Model model,
                               RedirectAttributes redirectAttributes) {
        User user = userService.findByEmail(authentication.getName()).orElseThrow();
        Job job = jobService.findById(id).orElseThrow(() -> new RuntimeException("Job not found"));
        
        // Ensure the job belongs to this employer
        if (!job.getEmployer().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "Unauthorized access");
            return "redirect:/employer/dashboard";
        }
        
        List<Application> applications = applicationService.findByJob(job);
        model.addAttribute("job", job);
        model.addAttribute("applications", applications);
        
        return "job-applicants";
    }

    @PostMapping("/applications/{id}/status")
    public String updateApplicationStatus(@PathVariable Long id, 
                                        @RequestParam ApplicationStatus status,
                                        RedirectAttributes redirectAttributes) {
        try {
            Application app = applicationService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Application status updated to " + status);
            return "redirect:/employer/jobs/" + app.getJob().getId() + "/applicants";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating status: " + e.getMessage());
            return "redirect:/employer/dashboard";
        }
    }
}
