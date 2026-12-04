package com.taskflow.api.config;

import com.taskflow.api.model.Role;
import com.taskflow.api.model.User;
import com.taskflow.api.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Crea el usuario de demostración admin / admin123 (con la contraseña cifrada en BCrypt)
 * solo si todavía no existe, para que reiniciar la aplicación no duplique datos.
 * Solo para desarrollo y talleres: no uses esta clave en producción.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(new User(
                        "admin",
                        "admin@taskflow.com",
                        passwordEncoder.encode("admin123"),
                        Role.ADMIN
                ));
            }
        };
    }
}
