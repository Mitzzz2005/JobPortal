package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import com.jobportal.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * REST API controller – exposes JSON endpoints under /api.
 * These are publicly accessible (see SecurityConfig).
 *
 * Endpoints:
 *   GET /api/jobs                       → all active jobs
 *   GET /api/jobs/category/{category}   → active jobs filtered by category
 *   GET /api/jobs/location/{city}       → active jobs filtered by location
 *   GET /api/jobs/{id}                  → single job by id
 *   GET /api/stats                      → dashboard counts
 */
@RestController
@RequestMapping("/api")
public class ApiJobController {

    private final JobService jobService;
    private final ApplicationService applicationService;
    private final UserService userService;

    public ApiJobController(JobService jobService,
                            ApplicationService applicationService,
                            UserService userService) {
        this.jobService = jobService;
        this.applicationService = applicationService;
        this.userService = userService;
    }

    /** GET /api/jobs – returns all active jobs as lightweight maps (avoids lazy-load issues). */
    @GetMapping("/jobs")
    public ResponseEntity<List<Map<String, Object>>> getAllJobs() {
        List<Map<String, Object>> result = jobService.getAllActiveJobs()
                .stream()
                .map(this::toJobMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /** GET /api/jobs/{id} – returns a single job. */
    @GetMapping("/jobs/{id}")
    public ResponseEntity<?> getJobById(@PathVariable Long id) {
        return jobService.findById(id)
                .<ResponseEntity<?>>map(job -> ResponseEntity.ok(toJobMap(job)))
                .orElse(ResponseEntity.notFound().build());
    }

    /** GET /api/jobs/category/{category} – active jobs in a given category. */
    @GetMapping("/jobs/category/{category}")
    public ResponseEntity<List<Map<String, Object>>> getJobsByCategory(
            @PathVariable String category) {
        List<Map<String, Object>> result = jobService.findByCategory(category)
                .stream()
                .map(this::toJobMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /** GET /api/jobs/location/{city} – active jobs in a given city. */
    @GetMapping("/jobs/location/{city}")
    public ResponseEntity<List<Map<String, Object>>> getJobsByLocation(
            @PathVariable String city) {
        List<Map<String, Object>> result = jobService.searchByLocation(city)
                .stream()
                .map(this::toJobMap)
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    /** GET /api/stats – dashboard-level counts and category breakdown. */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        List<Job> allJobs = jobService.getAllJobs();

        Map<String, Long> categoryCounts = allJobs.stream()
                .filter(j -> j.getCategory() != null)
                .collect(Collectors.groupingBy(Job::getCategory, Collectors.counting()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalJobs", allJobs.size());
        stats.put("totalApplications", applicationService.findAll().size());
        stats.put("totalUsers", userService.findAll().size());
        stats.put("categoryCounts", categoryCounts);

        return ResponseEntity.ok(stats);
    }

    // -----------------------------------------------------------------------
    // Helper: convert a Job entity to a plain Map so Jackson can serialize it
    // without triggering lazy-loading on circular User ↔ Job ↔ Application refs.
    // -----------------------------------------------------------------------
    private Map<String, Object> toJobMap(Job job) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", job.getId());
        map.put("title", job.getTitle());
        map.put("description", job.getDescription());
        map.put("skills", job.getSkills() != null ? job.getSkills() : "");
        map.put("salary", job.getSalary());
        map.put("location", job.getLocation());
        map.put("jobType", job.getJobType());
        map.put("experience", job.getExperience());
        map.put("category", job.getCategory());
        map.put("active", job.isActive());
        map.put("postedDate", job.getPostedDate() != null ? job.getPostedDate().toString() : null);
        if (job.getEmployer() != null) {
            Map<String, Object> emp = new HashMap<>();
            emp.put("id", job.getEmployer().getId());
            emp.put("name", job.getEmployer().getName());
            map.put("employer", emp);
        }
        return map;
    }
}
