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
        
        java.util.List<com.edt.model.entity.Ticket> allTickets = ticketRepository.findAll();
        long modificationTickets = allTickets.stream()
            .filter(t -> t.getType() == com.edt.model.entity.Ticket.TicketType.MODIFICATION)
            .count();
        long cancellationTickets = allTickets.stream()
            .filter(t -> t.getType() == com.edt.model.entity.Ticket.TicketType.CANCELLATION)
            .count();
        long pendingTickets = allTickets.stream()
            .filter(t -> t.getStatus() == com.edt.model.entity.Ticket.TicketStatus.PENDING)
            .count();
        long approvedTickets = allTickets.stream()
            .filter(t -> t.getStatus() == com.edt.model.entity.Ticket.TicketStatus.APPROVED)
            .count();
        long rejectedTickets = allTickets.stream()
            .filter(t -> t.getStatus() == com.edt.model.entity.Ticket.TicketStatus.REJECTED)
            .count();

        long totalRooms = locationRepository.count();
        long totalCourses = timetableEventRepository.count();


        java.util.List<com.edt.model.entity.timetable.TimetableEvent> events = timetableEventRepository.findAll();
        
        double utilizationRateWeek = calculateUtilization(events, 7, totalRooms);
        double utilizationRateMonth = calculateUtilization(events, 30, totalRooms);
        double utilizationRateYear = calculateUtilization(events, 365, totalRooms);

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
                .pendingTickets(pendingTickets)
                .approvedTickets(approvedTickets)
                .rejectedTickets(rejectedTickets)
                .totalRooms(totalRooms)
                .totalCourses(totalCourses)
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
        
        long capacitySeconds = totalRooms * 10 * 3600 * days;
        if (capacitySeconds == 0) return 0.0;

        double rate = (double) totalDurationSeconds / capacitySeconds * 100;
        return Math.round(rate * 100.0) / 100.0;
    }
}
