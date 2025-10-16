package com.tnsif.admin;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    // CRT method to create a default admin
    @Bean
    public CommandLineRunner createDefaultAdmin() {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User(
                        "admin",                          // username
                        passwordEncoder.encode("admin123"), // encrypted password
                        "ADMIN",                          // role
                        "admin@example.com",              // email
                        "9999999999",                     // phone
                        true,                             // active
                        "Management"                      // department
                );
                userRepository.save(admin);
                System.out.println("✅ Default admin created: username=admin, password=admin123");
            } else {
                System.out.println("ℹ Admin already exists, skipping default creation.");
            }
        };
    }
}