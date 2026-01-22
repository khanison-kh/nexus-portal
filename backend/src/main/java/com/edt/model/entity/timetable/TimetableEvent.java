package com.edt.model.entity.timetable;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.edt.model.entity.academics.StudentGroup;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.location.Location;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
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
@Table(name = "edt_events")
@AllArgsConstructor
public class TimetableEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Maps to UID field in ICS VEVENT */
    @Column(unique = true, nullable = false)
    private String icsUid;

    /** Maps to SUMMARY field in ICS VEVENT (e.g., "S.A.01 SAE Dev avancé") */
    private String summary;

    /** Extracted from DESCRIPTION field - multiple teachers can monitor an event (e.g., exams) */
    @ManyToMany
    @JoinTable(
        name = "edt_event_teachers",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "teacher_id")
    )
    private Set<Teacher> teachers = new HashSet<>();

    /** Extracted from DESCRIPTION field - multiple groups can attend the same event */
    @ManyToMany
    @JoinTable(
        name = "edt_event_student_groups",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "student_group_id")
    )
    private Set<StudentGroup> studentGroups = new HashSet<>();

    /** Maps to LOCATION field in ICS VEVENT - multiple rooms possible */
    @ManyToMany
    @JoinTable(
        name = "edt_event_locations",
        joinColumns = @JoinColumn(name = "event_id"),
        inverseJoinColumns = @JoinColumn(name = "location_id")
    )
    private Set<Location> locations = new HashSet<>();

    /** Maps to DTSTART field in ICS VEVENT */
    @Column(nullable = false)
    private Instant startAt;

    /** Maps to DTEND field in ICS VEVENT */
    @Column(nullable = false)
    private Instant endAt;
}
