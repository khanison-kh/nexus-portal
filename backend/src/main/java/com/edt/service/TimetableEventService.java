package com.edt.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.stereotype.Service;

import com.edt.dto.TimetableEventDto;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.location.Location;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.model.enums.StudentGroupCode;
import com.edt.repository.TimetableEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TimetableEventService {

    private final TimetableEventRepository timetableEventRepository;

    public List<TimetableEventDto> getEventsForGroupAndWeek(StudentGroupCode groupCode, LocalDate weekStart) {
        Instant start = weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = weekStart.plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant();

        return timetableEventRepository.findByStudentGroups_CodeAndStartAtBetween(groupCode, start, end)
            .stream()
            .map(this::toDto)
            .toList();
    }

    private TimetableEventDto toDto(TimetableEvent event) {
        List<String> locations = event.getLocations().stream()
            .map(Location::getName)
            .sorted()
            .toList();

        List<String> teachers = event.getTeachers().stream()
            .map(this::formatTeacher)
            .sorted()
            .toList();

        List<String> studentGroups = event.getStudentGroups().stream()
            .map(group -> formatStudentGroupCode(group.getCode().name()))
            .sorted()
            .toList();

        return new TimetableEventDto(
            event.getId(),
            event.getIcsUid(),
            event.getSummary(),
            event.getStartAt(),
            event.getEndAt(),
            locations,
            teachers,
            studentGroups
        );
    }

    private String formatTeacher(Teacher teacher) {
        String firstName = teacher.getFirstName() != null ? teacher.getFirstName().trim() : "";
        String lastName = teacher.getLastName() != null ? teacher.getLastName().trim() : "";
        return (firstName + " " + lastName).trim();
    }

    private String formatStudentGroupCode(String code) {
        if (code == null) {
            return "";
        }
        if (code.startsWith("BUT1") || code.startsWith("BUT2") || code.startsWith("BUT3")) {
            return code.substring(4);
        }
        return code;
    }
}
