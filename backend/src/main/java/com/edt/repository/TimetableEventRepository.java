package com.edt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.edt.model.entity.timetable.TimetableEvent;

@Repository
public interface TimetableEventRepository extends JpaRepository<TimetableEvent, Long> {
    Optional<TimetableEvent> findByIcsUid(String icsUid);
}
