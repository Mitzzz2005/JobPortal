package com.jobportal.service;

import com.jobportal.dto.JobDto;
import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class JobService {

    private final JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public Job createJob(JobDto dto, User employer) {
        Job job = new Job();
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setSkills(dto.getSkills());
        job.setSalary(dto.getSalary());
        job.setLocation(dto.getLocation());
        job.setJobType(dto.getJobType());
        job.setExperience(dto.getExperience());
        job.setCategory(dto.getCategory());
        job.setEmployer(employer);
        job.setActive(true);
        job.setPostedDate(LocalDate.now());
        return jobRepository.save(job);
    }

    @Transactional(readOnly = true)
    public List<Job> getAllActiveJobs() {
        return jobRepository.findByActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<Job> getAllJobs() {
        return jobRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Job> findById(Long id) {
        return jobRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Job> findByEmployer(User employer) {
        return jobRepository.findByEmployer(employer);
    }

    @Transactional(readOnly = true)
    public List<Job> findByCategory(String category) {
        return jobRepository.findByCategoryAndActiveTrue(category);
    }

    @Transactional(readOnly = true)
    public List<Job> searchByKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return getAllActiveJobs();
        return jobRepository.searchJobs(keyword);
    }

    @Transactional(readOnly = true)
    public List<Job> searchByLocation(String location) {
        return jobRepository.findByLocation(location);
    }

    @Transactional(readOnly = true)
    public List<Job> filterJobs(String location, String skills) {
        boolean hasLocation = location != null && !location.isBlank();
        boolean hasSkills = skills != null && !skills.isBlank();
        if (!hasLocation && !hasSkills) return getAllActiveJobs();
        if (hasLocation && !hasSkills) return jobRepository.findByLocation(location);
        if (!hasLocation && hasSkills) return jobRepository.findBySkills(skills);
        return jobRepository.findByLocationAndSkills(location, skills);
    }

    public Job updateJob(Long id, JobDto dto) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found: " + id));
        job.setTitle(dto.getTitle());
        job.setDescription(dto.getDescription());
        job.setSkills(dto.getSkills());
        job.setSalary(dto.getSalary());
        job.setLocation(dto.getLocation());
        job.setJobType(dto.getJobType());
        job.setExperience(dto.getExperience());
        return jobRepository.save(job);
    }

    public void toggleJobStatus(Long id) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Job not found: " + id));
        job.setActive(!job.isActive());
        jobRepository.save(job);
    }

    public void deleteJob(Long id) {
        jobRepository.deleteById(id);
    }
}
