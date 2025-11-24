package com.edt.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import java.time.LocalDateTime;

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

    private int priority; // 1 (Low) to 5 (High)

    @ManyToOne
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    public enum ConstraintType {
        PREFERENCE, UNAVAILABILITY
    }
}
