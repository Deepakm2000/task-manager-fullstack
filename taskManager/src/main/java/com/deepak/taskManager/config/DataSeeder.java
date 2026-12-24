package com.deepak.taskManager.config;

import com.deepak.taskManager.entity.Role;
import com.deepak.taskManager.entity.User;
import com.deepak.taskManager.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                userRepository.save(new User(null, "Admin", "admin@example.com",
                        passwordEncoder.encode("admin123"), Role.ADMIN));
                userRepository.save(new User(null, "Deepak", "deepak@example.com",
                        passwordEncoder.encode("user123"), Role.USER));
            }
        };
    }
}