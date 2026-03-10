package com.edt.config;

import com.edt.model.entity.identity.Role;
import com.edt.model.entity.identity.User;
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
    private final com.edt.repository.TeacherRepository teacherRepository;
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
            createDefaultUser("respo@respo.com", "respo", UserRole.EDT_SUPERVISOR);
            // 3. Initialize Teacher Accounts
            createDummyTeachersIfEmpty();
            createTeacherAccounts();
        };
    }

    private void createDummyTeachersIfEmpty() {
        if (teacherRepository.count() == 0) {
            teacherRepository.save(com.edt.model.entity.academics.Teacher.builder()
                    .firstName("Alain")
                    .lastName("Turing")
                    .build());
            teacherRepository.save(com.edt.model.entity.academics.Teacher.builder()
                    .firstName("Ada")
                    .lastName("Lovelace")
                    .build());
            teacherRepository.save(com.edt.model.entity.academics.Teacher.builder()
                    .firstName("John")
                    .lastName("Von Neumann")
                    .build());
            System.out.println("Initialized dummy teachers for testing.");
        }
    }

    private void createTeacherAccounts() {
        var role = roleRepository.findByName(UserRole.TEACHER)
                .orElseThrow(() -> new RuntimeException("Role TEACHER not found"));

        teacherRepository.findAll().forEach(teacher -> {
            if (teacher.getUser() == null) {
                String email = com.edt.service.UserImportExportService.generateEmail(
                        teacher.getFirstName(), teacher.getLastName(), UserRole.TEACHER);

                if (userRepository.findByEmail(email).isEmpty()) {
                    var user = User.builder()
                            .email(email)
                            .password(passwordEncoder.encode("Test123@"))
                            .build();
                    user.getRoles().add(role);

                    userRepository.save(user);

                    teacher.setUser(user);
                    teacherRepository.save(teacher);
                }
            }
        });
    }

    private void createDefaultUser(String email, String password, UserRole roleName) {
        if (userRepository.findByEmail(email).isEmpty()) {
            var role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new RuntimeException("Role not found: " + roleName));

            var user = User.builder()
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .build();
            user.getRoles().add(role);

            userRepository.save(user);
        }
    }
}
