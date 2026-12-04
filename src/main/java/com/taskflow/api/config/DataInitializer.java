package com.taskflow.api.config;

import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDemoUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            createUserIfMissing(userRepository, passwordEncoder, "user", "user@taskflow.com", "user123", Role.USER);
            createUserIfMissing(userRepository, passwordEncoder, "dev", "dev@taskflow.com", "dev123", Role.DEV);
            createUserIfMissing(userRepository, passwordEncoder, "admin", "admin@taskflow.com", "admin123", Role.ADMIN);
        };
    }

    private void createUserIfMissing(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            String username,
            String email,
            String rawPassword,
            Role role
    ) {
        if (!userRepository.existsByUsername(username)) {
            userRepository.save(new User(username, email, passwordEncoder.encode(rawPassword), role));
        }
    }
}
