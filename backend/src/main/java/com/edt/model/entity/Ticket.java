package com.edt.model.entity;

import java.time.LocalDateTime;

import com.edt.model.entity.academics.Course;
import com.edt.model.entity.identity.User;

import com.edt.model.entity.timetable.TimetableEvent;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tickets")
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TicketStatus status;

    @Enumerated(EnumType.STRING)
    private ModificationType modificationType;

    private LocalDateTime createdAt;

    private String request_reason;

    private LocalDateTime reply_date;

    @ManyToOne
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private TimetableEvent course;

    public enum ModificationType {
        DESCHEDULING,
        RESCHEDULING,
        ROOM_CHANGE,
        OTHER
    }

    public enum TicketStatus {
        PENDING, APPROVED, REJECTED, ARCHIVED
    }

    @ManyToOne
    @JoinColumn(name = "course_from_id")
    private TimetableEvent courseFrom;

    @ManyToOne
    @JoinColumn(name = "course_to_delete_id")
    private TimetableEvent courseToDelete;

    @ManyToOne
    @JoinColumn(name = "course_to_change_room_id")
    private TimetableEvent courseToChangeRoom;

    private LocalDateTime date_to;
}
