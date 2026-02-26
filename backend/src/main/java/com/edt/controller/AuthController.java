package com.edt.controller;

import com.edt.dto.AuthRequest;
import com.edt.dto.AuthResponse;
import com.edt.dto.RegisterRequest;
import com.edt.model.entity.identity.User;
import com.edt.model.enums.UserRole;
import com.edt.repository.UserRepository;
import com.edt.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@org.springframework.web.bind.annotation.CrossOrigin(origins = { "http://localhost:4200", "http://localhost",
                "http://localhost:80" })
public class AuthController {

        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;
        private final com.edt.repository.RoleRepository roleRepository;
        private final com.edt.repository.PersonRepository personRepository;
        // private final TeacherRepository teacherRepository;

        @PostMapping("/register")
        public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
                // 0. Check if user already exists
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                        return ResponseEntity.status(409).body("Email already exists");
                }

                // 1. Create User (Account)
                var user = new User();
                user.setEmail(request.getEmail());
                user.setPassword(passwordEncoder.encode(request.getPassword()));

                // Force STUDENT role
                var role = roleRepository.findByName(UserRole.STUDENT)
                                .orElseThrow(() -> new RuntimeException("Role STUDENT not found"));
                user.getRoles().add(role);

                userRepository.save(user);

                // 3. Generate Token
                var roles = user.getRoles().stream()
                                .map(r -> r.getName().name())
                                .collect(java.util.stream.Collectors.toList());

                var userDetails = org.springframework.security.core.userdetails.User.builder()
                                .username(user.getEmail())
                                .password(user.getPassword())
                                .roles(roles.toArray(String[]::new))
                                .build();

                var extraClaims = buildExtraClaims(user, roles);
                var jwtToken = jwtService.generateToken(extraClaims, userDetails);
                return ResponseEntity.ok(AuthResponse.builder().token(jwtToken).build());
        }

        @PostMapping("/login")
        public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getEmail(),
                                                request.getPassword()));
                var user = userRepository.findByEmail(request.getEmail())
                                .orElseThrow();

                var roles = user.getRoles().stream()
                                .map(r -> r.getName().name())
                                .collect(java.util.stream.Collectors.toList());

                var userDetails = org.springframework.security.core.userdetails.User.builder()
                                .username(user.getEmail())
                                .password(user.getPassword())
                                .roles(roles.toArray(String[]::new))
                                .build();

                var extraClaims = buildExtraClaims(user, roles);
                var jwtToken = jwtService.generateToken(extraClaims, userDetails);
                return ResponseEntity.ok(AuthResponse.builder().token(jwtToken).build());
        }

        private java.util.Map<String, Object> buildExtraClaims(User user, java.util.List<String> roles) {
                java.util.Map<String, Object> extraClaims = new java.util.HashMap<>();
                extraClaims.put("role", roles);
                personRepository.findByUserId(user.getId()).ifPresent(p -> {
                        if (p instanceof com.edt.model.entity.academics.Teacher) {
                                extraClaims.put("teacherId", p.getId());
                        } else if (p instanceof com.edt.model.entity.academics.Student) {
                                var s = (com.edt.model.entity.academics.Student) p;
                                if (s.getGroup() != null) {
                                        extraClaims.put("groupCode", s.getGroup().getCode().name());
                                }
                        }
                });
                return extraClaims;
        }
}
