package com.jobportal.controller;

import com.jobportal.dto.JobDto;
import com.jobportal.model.ApplicationStatus;
import com.jobportal.model.Job;
import com.jobportal.model.Role;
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
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final JobService jobService;
    private final ApplicationService applicationService;

    public AdminController(UserService userService, JobService jobService, ApplicationService applicationService) {
        this.userService = userService;
        this.jobService = jobService;
        this.applicationService = applicationService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Job> allJobs = jobService.getAllJobs();
        List<Job> activeJobs = jobService.getAllActiveJobs();

        model.addAttribute("totalUsers", userService.findAll().size());
        model.addAttribute("totalJobs", allJobs.size());
        model.addAttribute("activeJobs", activeJobs.size());
        model.addAttribute("totalApplications", applicationService.findAll().size());

        // Jobs per category
        Map<String, Long> categoryCounts = allJobs.stream()
                .filter(j -> j.getCategory() != null)
                .collect(Collectors.groupingBy(Job::getCategory, Collectors.counting()));
        model.addAttribute("categoryCounts", categoryCounts);

        // 5 most recently posted jobs for quick overview
        List<Job> recentJobs = allJobs.stream()
                .sorted(java.util.Comparator.comparing(Job::getId).reversed())
                .limit(5)
                .collect(Collectors.toList());
        model.addAttribute("recentJobs", recentJobs);

        return "admin-dashboard";
    }

    @GetMapping("/users")
    public String viewUsers(Model model) {
        List<User> students = userService.findByRole(Role.STUDENT);
        List<User> employers = userService.findByRole(Role.EMPLOYER);
        
        model.addAttribute("students", students);
        model.addAttribute("employers", employers);
        
        return "admin-users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    @GetMapping("/jobs")
    public String manageJobs(Model model) {
        model.addAttribute("jobs", jobService.getAllJobs());
        return "admin-jobs";
    }

    @PostMapping("/jobs/post")
    public String postJobByAdmin(@ModelAttribute JobDto jobDto, 
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            User admin = userService.findByEmail(authentication.getName()).orElseThrow();
            jobService.createJob(jobDto, admin);
            redirectAttributes.addFlashAttribute("success", "Job posted successfully by Admin!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error posting job: " + e.getMessage());
        }
        return "redirect:/admin/jobs";
    }

    @PostMapping("/jobs/toggle/{id}")
    public String toggleJobStatus(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobService.toggleJobStatus(id);
            redirectAttributes.addFlashAttribute("success", "Job status toggled.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error toggling job status: " + e.getMessage());
        }
        return "redirect:/admin/jobs";
    }

    @PostMapping("/jobs/delete/{id}")
    public String deleteJob(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            jobService.deleteJob(id);
            redirectAttributes.addFlashAttribute("success", "Job deleted successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting job: " + e.getMessage());
        }
        return "redirect:/admin/jobs";
    }

    @GetMapping("/applications")
    public String viewAllApplications(Model model) {
        model.addAttribute("applications", applicationService.findAll());
        return "admin-applications";
    }
}
