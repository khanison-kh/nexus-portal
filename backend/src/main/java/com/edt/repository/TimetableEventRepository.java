package com.edt.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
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

    List<TimetableEvent> findByStartAtBetween(Instant start, Instant end);

    List<TimetableEvent> findDistinctByTeachers_IdAndStartAtBetween(Long teacherId, Instant start, Instant end);

    @Query("""
        SELECT DISTINCT e FROM TimetableEvent e
        JOIN e.rooms r
        WHERE r.id = :roomId
        AND e.startAt < :end
        AND e.endAt > :start
        """)
    List<TimetableEvent> findDistinctByRoomIdAndOverlappingDates(
            @Param("roomId") Long roomId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    @Query("""
       SELECT e FROM TimetableEvent e
       JOIN e.rooms l
       WHERE l.id = :locationId
       AND e.startAt < :end
       AND e.endAt > :start
       """)
    List<TimetableEvent> findByLocationAndBetweenDates(
            Long locationId,
            Instant start,
            Instant end
    );

}
