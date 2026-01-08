package com.edt.model.entity.scheduling;

import java.time.LocalDateTime;

import com.edt.model.entity.academics.Teacher;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "constraints")
public class Constraint {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime startTime;
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    private ConstraintType type;

    private int priority; // 1 (preference), 2 (medium constraint), 3 (hard constraint)

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    public enum ConstraintType {
        PREFERENCE, UNAVAILABILITY
    }
}
