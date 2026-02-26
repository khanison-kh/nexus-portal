package com.edt.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.model.enums.StudentGroupCode;

@Repository
public interface TimetableEventRepository extends JpaRepository<TimetableEvent, Long> {
    Optional<TimetableEvent> findByIcsUid(String icsUid);

    List<TimetableEvent> findByStudentGroups_CodeAndStartAtBetween(
        StudentGroupCode code,
        Instant startAt,
        Instant endAt
    );

    List<TimetableEvent> findByStartAtBetween(Instant startAt, Instant endAt);
}
