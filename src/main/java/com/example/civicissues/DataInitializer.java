package com.example.civicissues;

import com.example.civicissues.model.ERole;
import com.example.civicissues.model.Role;
import com.example.civicissues.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        // Automatically insert roles into MongoDB if they don't exist yet
        if (roleRepository.count() == 0) {
            roleRepository.save(new Role(ERole.ROLE_CITIZEN));
            roleRepository.save(new Role(ERole.ROLE_OFFICIAL));
            roleRepository.save(new Role(ERole.ROLE_ADMIN));
            System.out.println("✅ Security Roles automatically initialized in MongoDB!");
        }
    }
}
