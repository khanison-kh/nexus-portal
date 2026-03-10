package com.edt.controller;

import com.edt.dto.UserDto;
import com.edt.model.entity.identity.Person;
import com.edt.model.entity.identity.Role;
import com.edt.model.entity.identity.User;
import com.edt.model.enums.UserRole;
import com.edt.repository.PersonRepository;
import com.edt.repository.RoleRepository;
import com.edt.repository.UserRepository;
import com.edt.service.UserImportExportService;
import com.edt.service.UserImportExportService.ImportReport;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = { "http://localhost:4200", "http://localhost", "http://localhost:80" })
public class UserController {

    private final UserRepository userRepository;
    private final PersonRepository personRepository;
    private final UserImportExportService importExportService;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final com.edt.repository.StudentGroupRepository studentGroupRepository;

    public UserController(UserRepository userRepository,
            PersonRepository personRepository,
            UserImportExportService importExportService,
            RoleRepository roleRepository,
            com.edt.repository.StudentGroupRepository studentGroupRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.personRepository = personRepository;
        this.importExportService = importExportService;
        this.roleRepository = roleRepository;
        this.studentGroupRepository = studentGroupRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ------------------------------------------------------------------
    // GET /api/users — Liste tous les comptes
    // ------------------------------------------------------------------
    @GetMapping
    public ResponseEntity<List<UserDto>> getAllUsers() {
        List<User> users = userRepository.findAll();

        Map<Long, Person> userPersonMap = personRepository.findAll().stream()
                .filter(p -> p.getUser() != null)
                .collect(Collectors.toMap(p -> p.getUser().getId(), p -> p));

        List<UserDto> userDtos = users.stream().map(user -> {
            Person person = userPersonMap.get(user.getId());

            String roleName = user.getRoles().stream()
                    .findFirst()
                    .map(Role::getName)
                    .map(Enum::name)
                    .orElse("UNKNOWN");

            String firstName = "", lastName = "", groupCode = null;
            if (person != null) {
                firstName = person.getFirstName();
                lastName = person.getLastName();
                if (person instanceof com.edt.model.entity.academics.Student student) {
                    if (student.getGroup() != null) {
                        groupCode = student.getGroup().getCode().name();
                    }
                }
            } else {
                // Fallback: extract from email local part (e.g. "jean.dupont@..." → "Jean" /
                // "Dupont")
                String localPart = user.getEmail().split("@")[0];
                String[] nameParts = localPart.split("\\.");
                if (nameParts.length >= 2) {
                    firstName = capitalize(nameParts[0]);
                    lastName = capitalize(nameParts[1]);
                } else {
                    firstName = capitalize(localPart);
                    lastName = "";
                }
            }

            return new UserDto(user.getId(), user.getEmail(), firstName, lastName, roleName, groupCode,
                    user.getCreatedAt());
        }).collect(Collectors.toList());

        return ResponseEntity.ok(userDtos);
    }

    // ------------------------------------------------------------------
    // POST /api/users — Créer un compte
    // ------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createUser(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        if (email == null || email.isBlank())
            return ResponseEntity.badRequest().body("L'email est obligatoire.");
        if (userRepository.findByEmail(email).isPresent())
            return ResponseEntity.badRequest().body("Cet email est déjà utilisé.");

        String roleStr = body.getOrDefault("role", "STUDENT");
        String password = body.getOrDefault("password", "changeme");
        String firstName = body.getOrDefault("firstName", "");
        String lastName = body.getOrDefault("lastName", "");

        UserRole roleEnum;
        try {
            roleEnum = UserRole.valueOf(roleStr);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Rôle invalide: " + roleStr);
        }

        Role roleEntity = roleRepository.findByName(roleEnum)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé"));

        User user = new User();
        user.setEmail(email.trim());
        user.setPassword(passwordEncoder.encode(password));
        user.getRoles().add(roleEntity);
        userRepository.save(user);

        // Create associated Person if name provided or if role is STUDENT/TEACHER
        if (!firstName.isBlank() || !lastName.isBlank() || roleEnum == UserRole.STUDENT
                || roleEnum == UserRole.TEACHER) {
            String groupCodeStr = body.get("groupCode");
            if (roleEnum == UserRole.STUDENT) {
                com.edt.model.entity.academics.Student person = new com.edt.model.entity.academics.Student();
                person.setFirstName(firstName);
                person.setLastName(lastName);
                person.setUser(user);

                if (groupCodeStr != null && !groupCodeStr.isBlank()) {
                    try {
                        com.edt.model.enums.StudentGroupCode code = com.edt.model.enums.StudentGroupCode
                                .valueOf(groupCodeStr.toUpperCase());
                        studentGroupRepository.findByCode(code).ifPresent(person::setGroup);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
                personRepository.save(person);
            } else {
                com.edt.model.entity.academics.Teacher person = new com.edt.model.entity.academics.Teacher();
                person.setFirstName(firstName);
                person.setLastName(lastName);
                person.setUser(user);
                personRepository.save(person);
            }
        }

        return ResponseEntity.status(201).body(Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "role", roleStr,
                "message", "Compte créé avec succès."));
    }

    // ------------------------------------------------------------------
    // POST /api/users/import — Import CSV/TXT
    // ------------------------------------------------------------------
    @PostMapping("/import")
    public ResponseEntity<?> importUsers(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Le fichier est vide.");
        }
        try {
            ImportReport report = importExportService.importFromFile(file);
            return ResponseEntity.ok(Map.of(
                    "created", report.created(),
                    "skipped", report.skipped(),
                    "errors", report.errors(),
                    "errorMessages", report.errorMessages()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().body("Erreur de lecture du fichier: " + e.getMessage());
        }
    }

    // ------------------------------------------------------------------
    // GET /api/users/export — Export CSV
    // ------------------------------------------------------------------
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportUsers() {
        byte[] csv = importExportService.exportToCsv();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"users_export.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csv);
    }

    // ------------------------------------------------------------------
    // PUT /api/users/{id} — Modifier un compte
    // ------------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null)
            return ResponseEntity.notFound().build();

        // Update email
        String newEmail = body.get("email");
        if (newEmail != null && !newEmail.isBlank() && !newEmail.equals(user.getEmail())) {
            if (userRepository.findByEmail(newEmail).isPresent()) {
                return ResponseEntity.badRequest().body("Cet email est déjà utilisé.");
            }
            user.setEmail(newEmail);
        }

        // Update password (optional — only if provided)
        String newPassword = body.get("password");
        if (newPassword != null && !newPassword.isBlank()) {
            user.setPassword(passwordEncoder.encode(newPassword));
        }

        // Update role
        String newRole = body.get("role");
        if (newRole != null && !newRole.isBlank()) {
            try {
                UserRole roleEnum = UserRole.valueOf(newRole);
                Role roleEntity = roleRepository.findByName(roleEnum)
                        .orElseThrow(() -> new RuntimeException("Rôle non trouvé"));
                user.getRoles().clear();
                user.getRoles().add(roleEntity);
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body("Rôle invalide: " + newRole);
            }
        }

        userRepository.save(user);

        // Update Person (firstName / lastName / group)
        String firstName = body.get("firstName");
        String lastName = body.get("lastName");
        String groupCodeStr = body.get("groupCode");

        personRepository.findAll().stream()
                .filter(p -> p.getUser() != null && p.getUser().getId().equals(id))
                .findFirst()
                .ifPresent(person -> {
                    if (firstName != null && !firstName.isBlank())
                        person.setFirstName(firstName);
                    if (lastName != null && !lastName.isBlank())
                        person.setLastName(lastName);

                    if (person instanceof com.edt.model.entity.academics.Student student) {
                        try {
                            if (groupCodeStr != null && !groupCodeStr.isBlank()) {
                                com.edt.model.enums.StudentGroupCode code = com.edt.model.enums.StudentGroupCode
                                        .valueOf(groupCodeStr.toUpperCase());
                                studentGroupRepository.findByCode(code).ifPresent(student::setGroup);
                            } else if (groupCodeStr != null && groupCodeStr.isBlank()) {
                                student.setGroup(null);
                            }
                        } catch (IllegalArgumentException ignored) {
                        }
                    }

                    personRepository.save(person);
                });

        return ResponseEntity.ok(Map.of("message", "Compte mis à jour avec succès."));
    }

    // ------------------------------------------------------------------
    // DELETE /api/users/{id} — Supprimer un compte
    // ------------------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        User user = userRepository.findById(id).orElse(null);
        if (user == null)
            return ResponseEntity.notFound().build();

        // Remove linked Person first (FK constraint)
        personRepository.findAll().stream()
                .filter(p -> p.getUser() != null && p.getUser().getId().equals(id))
                .findFirst()
                .ifPresent(personRepository::delete);

        userRepository.delete(user);
        return ResponseEntity.ok(Map.of("message", "Compte supprimé."));
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------
    private static String capitalize(String s) {
        if (s == null || s.isBlank())
            return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }
}
