package com.edt.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import com.edt.dto.RoomFreeSlotDto;
import com.edt.repository.RoomRepository;
import org.springframework.stereotype.Service;

import com.edt.dto.TimetableEventDto;
import com.edt.model.entity.Room.Room;
import com.edt.model.entity.academics.Student;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.identity.Person;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.model.enums.StudentGroupCode;
import com.edt.repository.PersonRepository;
import com.edt.repository.TimetableEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TimetableEventService {

    private final TimetableEventRepository timetableEventRepository;
    private final RoomRepository locationRepository;
    private final PersonRepository personRepository;

    public List<TimetableEventDto> getEventsForGroupAndWeek(StudentGroupCode groupCode, LocalDate weekStart) {
        Instant start = weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = weekStart.plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant();

        return timetableEventRepository.findByStudentGroups_CodeAndStartAtBetween(groupCode, start, end)
            .stream()
            .map(this::toDto)
            .toList();
    }

    private TimetableEventDto toDto(TimetableEvent event) {
        List<String> rooms = event.getRooms().stream()
            .map(Room::getName)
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
            rooms,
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

    public List<TimetableEventDto> getEventsBetweenDatesAndTeacher(Instant start, Instant end, Long teacherId) {
        return timetableEventRepository.findByStartAtBetween(start, end).stream()
                .filter(event -> teacherId == null ||
                        event.getTeachers().stream()
                                .anyMatch(teacher -> teacher.getId().equals(teacherId)))
                .map(this::toDto)
                .toList();
    }

    public List<TimetableEventDto> getEventsBetweenDates(Instant start, Instant end, Long userId, Long teacherId) {
        if (userId != null) {
            Person person = personRepository.findByUserId(userId).orElse(null);
            if (person instanceof Teacher teacher) {
                return timetableEventRepository.findDistinctByTeachers_IdAndStartAtBetween(teacher.getId(), start, end)
                        .stream()
                        .map(this::toDto)
                        .toList();
            }
            if (person instanceof Student student && student.getGroup() != null) {
                return timetableEventRepository.findByStudentGroups_CodeAndStartAtBetween(student.getGroup().getCode(), start, end)
                        .stream()
                        .map(this::toDto)
                        .toList();
            }
            return List.of();
        }

        return getEventsBetweenDatesAndTeacher(start, end, teacherId);
    }

    public List<RoomFreeSlotDto> getFreeSlotsByRoom(
            LocalDate startDate,
            LocalDate endDate,
            LocalTime startTime,
            LocalTime endTime
    ) {

        ZoneId zone = ZoneId.systemDefault();

        if (startTime == null) {
            startTime = LocalTime.MIN;
        }
        if (endTime == null) {
            endTime = LocalTime.MAX;
        }

        List<Room> locations = locationRepository.findAll();
        List<RoomFreeSlotDto> result = new ArrayList<>();

        List<LocalTime[]> preferredSlots = List.of(
                new LocalTime[]{LocalTime.of(14,0), LocalTime.of(16,0)},
                new LocalTime[]{LocalTime.of(16,0), LocalTime.of(18,0)}
        );

        List<LocalTime[]> fallbackSlots = List.of(
                new LocalTime[]{LocalTime.of(13,30), LocalTime.of(15,30)},
                new LocalTime[]{LocalTime.of(15,30), LocalTime.of(17,30)}
        );

        List<LocalTime[]> morningSlots = List.of(
                new LocalTime[]{LocalTime.of(8,0), LocalTime.of(10,0)},
                new LocalTime[]{LocalTime.of(10,0), LocalTime.of(12,0)}
        );

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {

            for (Room location : locations) {

                Instant dayStart = date.atStartOfDay(zone).toInstant();
                Instant dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant();

                List<TimetableEvent> events =
                        timetableEventRepository.findByLocationAndBetweenDates(
                                location.getId(), dayStart, dayEnd
                        );

                checkAndAddSlots(date, location,
                        filterSlots(morningSlots, startTime, endTime),
                        events, result, zone);

                boolean preferredFound = checkAndAddSlots(date, location,
                        filterSlots(preferredSlots, startTime, endTime),
                        events, result, zone);

                if (!preferredFound) {
                    checkAndAddSlots(date, location,
                            filterSlots(fallbackSlots, startTime, endTime),
                            events, result, zone);
                }
            }
        }

        return result;
    }

    private List<LocalTime[]> filterSlots(
            List<LocalTime[]> slots,
            LocalTime startTime,
            LocalTime endTime
    ) {
        return slots.stream()
                .filter(slot ->
                        !slot[0].isBefore(startTime) &&
                                !slot[1].isAfter(endTime)
                )
                .toList();
    }

    private boolean checkAndAddSlots(
            LocalDate date,
            Room location,
            List<LocalTime[]> slots,
            List<TimetableEvent> events,
            List<RoomFreeSlotDto> result,
            ZoneId zone
    ) {

        boolean atLeastOneAdded = false;

        for (LocalTime[] slot : slots) {

            Instant slotStart = date.atTime(slot[0]).atZone(zone).toInstant();
            Instant slotEnd = date.atTime(slot[1]).atZone(zone).toInstant();

            boolean overlaps = events.stream().anyMatch(event ->
                    !(slotEnd.isBefore(event.getStartAt()) ||
                            slotStart.isAfter(event.getEndAt()))
            );

            if (!overlaps) {
                result.add(new RoomFreeSlotDto(
                        location.getId(),
                        location.getName(),
                        slotStart,
                        slotEnd
                ));
                atLeastOneAdded = true;
            }
        }

        return atLeastOneAdded;
    }
}
