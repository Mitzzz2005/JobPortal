package com.jobportal.config;

import com.jobportal.dto.RegisterDto;
import com.jobportal.model.Role;
import com.jobportal.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserService userService;

    public DataSeeder(UserService userService) {
        this.userService = userService;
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
    }
}
