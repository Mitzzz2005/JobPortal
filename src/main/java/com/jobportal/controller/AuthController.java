package com.jobportal.controller;

import com.jobportal.dto.RegisterDto;
import com.jobportal.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.jobportal.service.JobService;
import com.jobportal.model.Job;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class AuthController {

    private final UserService userService;
    private final JobService jobService;

    public AuthController(UserService userService, JobService jobService) {
        this.userService = userService;
        this.jobService = jobService;
    }

    @GetMapping("/")
    public String index(Model model) {
        java.util.List<Job> allJobs = jobService.getAllActiveJobs();
        Map<String, Long> categoryCounts = allJobs.stream()
            .filter(j -> j.getCategory() != null)
            .collect(Collectors.groupingBy(Job::getCategory, Collectors.counting()));
        model.addAttribute("categoryCounts", categoryCounts);
        
        // Add 6 most recent featured jobs
        java.util.List<Job> featuredJobs = allJobs.stream()
            .sorted(java.util.Comparator.comparing(Job::getId).reversed())
            .limit(6)
            .collect(Collectors.toList());
        model.addAttribute("featuredJobs", featuredJobs);
        
        return "index";
    }

    @GetMapping("/jobs/category/{categoryName}")
    public String jobsByCategory(@PathVariable String categoryName, Model model) {
        model.addAttribute("categoryName", categoryName);
        model.addAttribute("jobs", jobService.findByCategory(categoryName));
        return "category-jobs";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new RegisterDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") RegisterDto registerDto,
                               BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "register";
        }
        
        try {
            userService.register(registerDto);
            return "redirect:/login?success";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}
