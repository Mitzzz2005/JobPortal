package com.jobportal.service;

import com.jobportal.model.Company;
import com.jobportal.model.Job;
import com.jobportal.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final com.jobportal.repository.JobRepository jobRepository;

    public CompanyService(CompanyRepository companyRepository, com.jobportal.repository.JobRepository jobRepository) {
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
    }

    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public Optional<Company> getCompanyById(Long id) {
        return companyRepository.findById(id);
    }

    public Company saveCompany(Company company) {
        return companyRepository.save(company);
    }

    public List<Job> getJobsByCompanyId(Long id) {
        return jobRepository.findByCompanyId(id);
    }
}
