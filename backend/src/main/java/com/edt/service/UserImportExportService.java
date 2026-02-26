package com.edt.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.edt.model.entity.academics.Student;

import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.identity.Role;
import com.edt.model.entity.identity.User;
import com.edt.model.enums.StudentGroupCode;
import com.edt.model.enums.UserRole;
import com.edt.repository.RoleRepository;
import com.edt.repository.StudentGroupRepository;
import com.edt.repository.StudentRepository;
import com.edt.repository.TeacherRepository;
import com.edt.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Service to handle bulk import and export of user accounts.
 *
 * File format (semicolon-separated, one user per line):
 * nom;prenom;adresseMail;typeCompte;groupe;numeroICS
 *
 * Email auto-generation rules:
 * - Spaces in names replaced by '-', accents removed, lowercased
 * - Student : nom.prenom@etu.univ-lyon1.fr
 * - Teacher/Vacataire : nom.prenom@univ-lyon1.fr
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserImportExportService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final StudentGroupRepository studentGroupRepository;
    private final PasswordEncoder passwordEncoder;

    // -------------------------------------------------------------------------
    // IMPORT
    // -------------------------------------------------------------------------

    public record ImportReport(int created, int skipped, int errors, List<String> errorMessages) {
    }

    @Transactional
    public ImportReport importFromFile(MultipartFile file) throws IOException {
        int created = 0, skipped = 0, errors = 0;
        List<String> errorMessages = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {

            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                // Skip empty lines and header
                if (line.isBlank() || line.toLowerCase().startsWith("nom"))
                    continue;

                try {
                    boolean wasCreated = processLine(line, lineNumber);
                    if (wasCreated)
                        created++;
                    else
                        skipped++;
                } catch (Exception e) {
                    errors++;
                    errorMessages.add("Ligne " + lineNumber + ": " + e.getMessage());
                    log.warn("Import error at line {}: {}", lineNumber, e.getMessage());
                }
            }
        }

        log.info("Import completed: {} created, {} skipped, {} errors", created, skipped, errors);
        return new ImportReport(created, skipped, errors, errorMessages);
    }

    /**
     * Processes a single CSV line. Returns true if created, false if skipped
     * (duplicate).
     */
    private boolean processLine(String line, int lineNumber) {
        String[] parts = line.split(";", -1);
        if (parts.length < 4) {
            throw new IllegalArgumentException(
                    "Format invalide, colonnes insuffisantes (attendu: nom;prenom;mail;typeCompte[;groupe][;numeroICS])");
        }

        String nom = parts[0].trim();
        String prenom = parts[1].trim();
        String mailInput = parts[2].trim();
        String type = parts[3].trim().toLowerCase();
        String groupe = parts.length > 4 ? parts[4].trim() : "";
        String icsStr = parts.length > 5 ? parts[5].trim() : "";

        // Determine role
        UserRole role = switch (type) {
            case "etudiant" -> UserRole.STUDENT;
            case "enseignant" -> UserRole.TEACHER;
            case "vacataire" -> UserRole.TEACHER;
            default -> throw new IllegalArgumentException("typeCompte inconnu: '" + type + "'");
        };

        // Build email: use provided one if non-empty, otherwise generate
        String email = mailInput.isBlank() ? generateEmail(nom, prenom, role) : mailInput;

        // Check duplicate
        if (userRepository.findByEmail(email).isPresent()) {
            log.debug("Skipping duplicate email: {}", email);
            return false;
        }

        // Default password: Test123@
        String password = "Test123@";

        // Create User account
        Role roleEntity = roleRepository.findByName(role)
                .orElseThrow(() -> new RuntimeException("Rôle non trouvé: " + role));

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.getRoles().add(roleEntity);
        userRepository.save(user);

        // Parse optional ADE resource ID
        Integer adeId = null;
        if (!icsStr.isBlank()) {
            try {
                adeId = Integer.parseInt(icsStr);
            } catch (NumberFormatException ignored) {
            }
        }

        // Create Person sub-entity
        if (role == UserRole.STUDENT) {
            Student student = new Student();
            student.setFirstName(prenom);
            student.setLastName(nom);
            student.setAdeResourceId(adeId);
            student.setUser(user);

            // Resolve group
            if (!groupe.isBlank()) {
                String normalizedCode = groupe.replace(" ", "").toUpperCase();
                try {
                    StudentGroupCode code = StudentGroupCode.valueOf(normalizedCode);
                    studentGroupRepository.findByCode(code).ifPresent(student::setGroup);
                } catch (IllegalArgumentException e) {
                    log.warn("Groupe inconnu '{}' pour {}", groupe, email);
                }
            }
            studentRepository.save(student);

        } else {
            Teacher teacher = new Teacher();
            teacher.setFirstName(prenom);
            teacher.setLastName(nom);
            teacher.setAdeResourceId(adeId);
            teacher.setUser(user);
            teacherRepository.save(teacher);
        }

        log.info("Created {} account: {}", role, email);
        return true;
    }

    // -------------------------------------------------------------------------
    // EXPORT
    // -------------------------------------------------------------------------

    public byte[] exportToCsv() {
        StringBuilder sb = new StringBuilder();
        // Header
        sb.append("nom;prenom;adresseMail;typeCompte;groupe;numeroICS\n");

        userRepository.findAll().forEach(user -> {
            String email = user.getEmail();
            String roleStr = user.getRoles().stream()
                    .findFirst()
                    .map(r -> r.getName().name())
                    .orElse("UNKNOWN");

            // Try to find Person info
            String nom = "", prenom = "", groupe = "", ics = "";
            String type = switch (roleStr) {
                case "STUDENT" -> "etudiant";
                case "TEACHER" -> "enseignant";
                case "ADMINISTRATOR" -> "administrateur";
                case "SECRETARY" -> "secretaire";
                case "EDT_SUPERVISOR" -> "responsable_edt";
                default -> roleStr.toLowerCase();
            };

            // Look for student
            var studentOpt = studentRepository.findAll().stream()
                    .filter(s -> s.getUser() != null && s.getUser().getId().equals(user.getId()))
                    .findFirst();
            if (studentOpt.isPresent()) {
                Student s = studentOpt.get();
                nom = nvl(s.getLastName());
                prenom = nvl(s.getFirstName());
                groupe = s.getGroup() != null ? s.getGroup().getCode().name() : "";
                ics = s.getAdeResourceId() != null ? String.valueOf(s.getAdeResourceId()) : "";
            } else {
                // Look for teacher
                var teacherOpt = teacherRepository.findAll().stream()
                        .filter(t -> t.getUser() != null && t.getUser().getId().equals(user.getId()))
                        .findFirst();
                if (teacherOpt.isPresent()) {
                    Teacher t = teacherOpt.get();
                    nom = nvl(t.getLastName());
                    prenom = nvl(t.getFirstName());
                    ics = t.getAdeResourceId() != null ? String.valueOf(t.getAdeResourceId()) : "";
                }
            }

            sb.append(nom).append(";")
                    .append(prenom).append(";")
                    .append(email).append(";")
                    .append(type).append(";")
                    .append(groupe).append(";")
                    .append(ics).append("\n");
        });

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Generates an email from name components.
     * Spaces → '-', accents removed, lowercased.
     * Student: nom.prenom@etu.univ-lyon1.fr
     * Teacher: nom.prenom@univ-lyon1.fr
     */
    public static String generateEmail(String nom, String prenom, UserRole role) {
        String n = normalize(nom);
        String p = normalize(prenom);
        String domain = (role == UserRole.STUDENT) ? "etu.univ-lyon1.fr" : "univ-lyon1.fr";
        return n + "." + p + "@" + domain;
    }

    /**
     * Normalizes a name part: lowercase, remove accents, replace spaces with '-'.
     */
    private static String normalize(String s) {
        if (s == null)
            return "";
        String nfd = Normalizer.normalize(s, Normalizer.Form.NFD);
        return nfd.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                .toLowerCase()
                .trim()
                .replace(" ", "-");
    }

    private static String nvl(String s) {
        return s != null ? s : "";
    }
}
