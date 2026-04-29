package com.jobportal.service;

import com.jobportal.model.*;
import com.jobportal.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ApplicationService {

    private final ApplicationRepository applicationRepository;

    public ApplicationService(ApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public Application apply(User user, Job job, String coverLetter) {
        if (applicationRepository.existsByUserAndJob(user, job)) {
            throw new RuntimeException("You have already applied for this job.");
        }
        Application application = new Application();
        application.setUser(user);
        application.setJob(job);
        application.setCoverLetter(coverLetter);
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDate.now());
        return applicationRepository.save(application);
    }

    @Transactional(readOnly = true)
    public List<Application> findByUser(User user) {
        return applicationRepository.findByUser(user);
    }

    @Transactional(readOnly = true)
    public List<Application> findByJob(Job job) {
        return applicationRepository.findByJob(job);
    }

    @Transactional(readOnly = true)
    public List<Application> findAll() {
        return applicationRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Application> findById(Long id) {
        return applicationRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public boolean hasApplied(User user, Job job) {
        return applicationRepository.existsByUserAndJob(user, job);
    }

    public Application applyDetailed(User user, Job job, com.jobportal.dto.ApplyJobDto dto, String resumePath) {
        if (user != null && applicationRepository.existsByUserAndJob(user, job)) {
            throw new RuntimeException("You have already applied for this job.");
        }
        Application application = new Application();
        if (user != null) {
            application.setUser(user);
        }
        application.setJob(job);
        application.setApplicantName(dto.getApplicantName());
        application.setEmail(dto.getEmail());
        application.setPhone(dto.getPhone());
        application.setGender(dto.getGender());
        application.setDateOfBirth(dto.getDateOfBirth());
        application.setDegree(dto.getDegree());
        application.setCollegeName(dto.getCollegeName());
        application.setYearOfPassing(dto.getYearOfPassing());
        application.setResumePath(resumePath);
        
        application.setStatus(ApplicationStatus.APPLIED);
        application.setAppliedDate(LocalDate.now());
        return applicationRepository.save(application);
    }

    public Application updateStatus(Long applicationId, ApplicationStatus newStatus) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found: " + applicationId));
        app.setStatus(newStatus);
        return applicationRepository.save(app);
    }

    public void deleteApplication(Long id) {
        applicationRepository.deleteById(id);
    }
}
