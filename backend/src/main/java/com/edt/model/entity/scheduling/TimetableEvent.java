package com.edt.model.entity.scheduling;

import java.time.Instant;

import com.edt.model.entity.academics.Course;
import com.edt.model.entity.academics.StudentGroup;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.location.Room;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents an event in the timetable, typically a class session.
 * Represents a VEVENT in an ICS calendar.
 */
@Data
@NoArgsConstructor
@Entity
@AllArgsConstructor
public class TimetableEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String icsUid;

    private String summary; // equivalent to title

    @ManyToOne
    private Course course;

    @ManyToOne
    private Teacher teacher;

    @ManyToOne
    private StudentGroup studentGroup;

    @ManyToOne
    private Room room;

    @Column(nullable = false)
    private Instant startAt;

    @Column(nullable = false)
    private Instant endAt;
}
