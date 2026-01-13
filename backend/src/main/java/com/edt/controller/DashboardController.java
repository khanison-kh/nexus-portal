package com.edt.controller;

import com.edt.dto.DashboardStatsResponse;
import com.edt.repository.StudentRepository;
import com.edt.repository.TeacherRepository;
import com.edt.repository.TicketRepository;
import com.edt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final TicketRepository ticketRepository;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats() {
        long activeUsers = userRepository.count();
        long students = studentRepository.count();
        long teachers = teacherRepository.count();
        long totalTickets = ticketRepository.count();
        
        // Hardcoded values as requested for now
        long modificationTickets = 235;
        long cancellationTickets = 117;

        DashboardStatsResponse response = DashboardStatsResponse.builder()
                .activeUsers(activeUsers)
                .students(students)
                .teachers(teachers)
                .totalTickets(totalTickets)
                .modificationTickets(modificationTickets)
                .cancellationTickets(cancellationTickets)
                .build();

        return ResponseEntity.ok(response);
    }
}
