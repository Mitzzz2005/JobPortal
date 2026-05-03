package com.jobportal.config;

import com.jobportal.dto.RegisterDto;
import com.jobportal.model.Role;
import com.jobportal.service.UserService;
import com.jobportal.service.CompanyService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserService userService;
    private final CompanyService companyService;
    private final com.jobportal.repository.JobRepository jobRepository;

    public DataSeeder(UserService userService, CompanyService companyService, com.jobportal.repository.JobRepository jobRepository) {
        this.userService = userService;
        this.companyService = companyService;
        this.jobRepository = jobRepository;
    }

    @Override
    public void run(String... args) {
        // Create an initial admin if not exists
        if (userService.findByEmail("admin@jobportal.com").isEmpty()) {
            RegisterDto adminDto = new RegisterDto();
            adminDto.setName("System Admin");
            adminDto.setEmail("admin@jobportal.com");
            adminDto.setPassword("admin123");
            adminDto.setRole("ADMIN");
            
            userService.register(adminDto);
            System.out.println("Default admin created: admin@jobportal.com / admin123");
        }

        // Seed Companies if none exist
        if (companyService.getAllCompanies().isEmpty()) {
            com.jobportal.model.Company c1 = new com.jobportal.model.Company("TechCorp Solutions", "https://img.icons8.com/color/512/google-logo.png", 4.8, 1250, "Mountain View, CA", "Leading global technology company focused on search, AI, and cloud computing.");
            com.jobportal.model.Company c2 = new com.jobportal.model.Company("Innovate Soft", "https://img.icons8.com/color/512/microsoft.png", 4.5, 850, "Redmond, WA", "Empowering every person and organization on the planet to achieve more through software.");
            com.jobportal.model.Company c3 = new com.jobportal.model.Company("CloudSphere", "https://img.icons8.com/color/512/amazon.png", 4.2, 2100, "Seattle, WA", "Global leader in e-commerce, cloud computing, and digital streaming services.");
            
            companyService.saveCompany(c1);
            companyService.saveCompany(c2);
            companyService.saveCompany(c3);

            // Link existing jobs to these companies for demo
            List<com.jobportal.model.Job> jobs = jobRepository.findAll();
            if (!jobs.isEmpty()) {
                for (int i = 0; i < jobs.size(); i++) {
                    if (i % 3 == 0) jobs.get(i).setCompany(c1);
                    else if (i % 3 == 1) jobs.get(i).setCompany(c2);
                    else jobs.get(i).setCompany(c3);
                }
                jobRepository.saveAll(jobs);
            }
            System.out.println("Sample companies seeded and jobs linked.");
        }
    }
}
