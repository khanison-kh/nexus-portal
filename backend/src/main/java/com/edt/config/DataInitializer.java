package com.edt.config;

import com.edt.model.entity.identity.Role;
<<<<<<< HEAD
=======
import com.edt.model.entity.identity.User;
>>>>>>> feature/ConnexionPage
import com.edt.model.enums.UserRole;
import com.edt.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final com.edt.repository.UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initializeRoles() {
        return args -> {
            // 1. Initialize Roles
            Arrays.stream(UserRole.values()).forEach(roleName -> {
                if (roleRepository.findByName(roleName).isEmpty()) {
                    roleRepository.save(Role.builder().name(roleName).build());
                }
            });

            // 2. Initialize Default Users
            createDefaultUser("admin@admin.com", "admin", UserRole.ADMINISTRATOR);
            createDefaultUser("etudiant@etudiant.com", "etudiant", UserRole.STUDENT);
            createDefaultUser("enseignant@enseignant.com", "enseignant", UserRole.TEACHER);
            createDefaultUser("secretaire@secretaire.com", "secretaire", UserRole.SECRETARY);
            createDefaultUser("responsable@responsable.com", "responsable", UserRole.EDT_SUPERVISOR);
        };
    }

    private void createDefaultUser(String email, String password, UserRole roleName) {
        if (userRepository.findByEmail(email).isEmpty()) {
            var role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));
            
<<<<<<< HEAD
            var user = com.edt.model.entity.identity.User.builder()
=======
            var user = User.builder()
>>>>>>> feature/ConnexionPage
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .build();
            user.getRoles().add(role);
            
            userRepository.save(user);
        }
    }
}
