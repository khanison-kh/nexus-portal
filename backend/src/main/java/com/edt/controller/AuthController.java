package com.edt.controller;

import com.edt.dto.AuthRequest;
import com.edt.dto.AuthResponse;
import com.edt.dto.RegisterRequest;

import com.edt.model.entity.User;
import com.edt.model.enums.UserRole;
import com.edt.repository.UserRepository;
import com.edt.repository.StudentRepository;
import com.edt.repository.TeacherRepository;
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
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final com.edt.repository.RoleRepository roleRepository;

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        // 1. Create User (Account)
        var user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        var role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found"));
        user.getRoles().add(role);
        
        if (request.getRole() == UserRole.STUDENT) {
            var student = new com.edt.model.entity.Student();
            student.setFirstName(request.getFirstName());
            student.setLastName(request.getLastName());
            student.setUser(user);
            studentRepository.save(student);
        } else if (request.getRole() == UserRole.TEACHER) {
            var teacher = new com.edt.model.entity.Teacher();
            teacher.setFirstName(request.getFirstName());
            teacher.setLastName(request.getLastName());
            teacher.setUser(user);
            teacherRepository.save(teacher);
        } else {
            userRepository.save(user);
        }

        // 3. Generate Token
        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRoles().stream()
                        .map(r -> r.getName().name())
                        .toArray(String[]::new))
                .build();
                
        var jwtToken = jwtService.generateToken(userDetails);
        return ResponseEntity.ok(AuthResponse.builder().token(jwtToken).build());
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow();
        
        var userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRoles().stream()
                        .map(r -> r.getName().name())
                        .toArray(String[]::new))
                .build();
                
        var jwtToken = jwtService.generateToken(userDetails);
        return ResponseEntity.ok(AuthResponse.builder().token(jwtToken).build());
    }
}
