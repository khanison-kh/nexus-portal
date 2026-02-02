package com.edt.controller;

import com.edt.dto.DashboardStatsResponse;
import com.edt.repository.StudentRepository;
import com.edt.repository.TeacherRepository;
import com.edt.repository.TicketRepository;
import com.edt.repository.UserRepository;
import com.edt.repository.LocationRepository;
import com.edt.repository.TimetableEventRepository;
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
    private final LocationRepository locationRepository;
    private final TimetableEventRepository timetableEventRepository;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStatsResponse> getDashboardStats() {
        long activeUsers = userRepository.count();
        long students = studentRepository.count();
        long teachers = teacherRepository.count();
        long totalTickets = ticketRepository.count();
        
        // Real Tickets logic
        long modificationTickets = ticketRepository.findAll().stream()
            .filter(t -> t.getType() == com.edt.model.entity.Ticket.TicketType.MODIFICATION)
            .count();
        long cancellationTickets = ticketRepository.findAll().stream()
            .filter(t -> t.getType() == com.edt.model.entity.Ticket.TicketType.CANCELLATION)
            .count();

        // Real Rooms Count
        long totalRooms = locationRepository.count();

        // Utilization Rates (Basic approximation based on event count * duration)
        // Ideally we query DB for specific time ranges. 
        // Here we fetch all events and filter in memory for simplicity in this step.
        java.util.List<com.edt.model.entity.timetable.TimetableEvent> events = timetableEventRepository.findAll();
        
        double utilizationRateWeek = calculateUtilization(events, 7, totalRooms);
        double utilizationRateMonth = calculateUtilization(events, 30, totalRooms);
        double utilizationRateYear = calculateUtilization(events, 365, totalRooms);

        // Compute evolution (Java-side grouping for simplicity)
        java.util.List<com.edt.model.entity.identity.User> allUsers = userRepository.findAll();
        java.util.Map<String, Long> evolution = allUsers.stream()
            .map(u -> {
                if (u.getCreatedAt() != null) {
                    return u.getCreatedAt().toLocalDate().withDayOfMonth(1).toString(); // yyyy-MM-01
                }
                return java.time.LocalDate.now().withDayOfMonth(1).toString(); // Default if null
            })
            .collect(java.util.stream.Collectors.groupingBy(
                date -> date, 
                java.util.stream.Collectors.counting()
            ));

        DashboardStatsResponse response = DashboardStatsResponse.builder()
                .activeUsers(activeUsers)
                .students(students)
                .teachers(teachers)
                .totalTickets(totalTickets)
                .modificationTickets(modificationTickets)
                .cancellationTickets(cancellationTickets)
                .totalRooms(totalRooms)
                .utilizationRateWeek(utilizationRateWeek)
                .utilizationRateMonth(utilizationRateMonth)
                .utilizationRateYear(utilizationRateYear)
                .userEvolution(evolution)
                .build();

        return ResponseEntity.ok(response);
    }

    private double calculateUtilization(java.util.List<com.edt.model.entity.timetable.TimetableEvent> events, int days, long totalRooms) {
        if (totalRooms == 0) return 0.0;
        
        java.time.Instant now = java.time.Instant.now();
        java.time.Instant start = now.minus(java.time.Duration.ofDays(days));

        long totalDurationSeconds = events.stream()
            .filter(e -> e.getStartAt().isAfter(start) && e.getStartAt().isBefore(now))
            .mapToLong(e -> java.time.Duration.between(e.getStartAt(), e.getEndAt()).getSeconds())
            .sum();
        
        // Capacity: Total Rooms * 10 hours/day * days
        long capacitySeconds = totalRooms * 10 * 3600 * days;
        if (capacitySeconds == 0) return 0.0;

        double rate = (double) totalDurationSeconds / capacitySeconds * 100;
        return Math.round(rate * 100.0) / 100.0; // round to 2 decimals
    }
}
