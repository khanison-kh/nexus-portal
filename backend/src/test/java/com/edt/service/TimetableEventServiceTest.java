package com.edt.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.edt.dto.TimetableEventDto;
import com.edt.model.entity.Room.Room;
import com.edt.model.entity.academics.StudentGroup;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.model.enums.StudentGroupCode;
import com.edt.repository.RoomRepository;
import com.edt.repository.TimetableEventRepository;

class TimetableEventServiceTest {

    private final TimetableEventRepository repository = mock(TimetableEventRepository.class);
    private final RoomRepository locationRepository = mock(RoomRepository.class);

    private final TimetableEventService service =
            new TimetableEventService(repository, locationRepository);

    @Test
    @DisplayName("Should query repository with week bounds")
    void shouldQueryRepositoryWithWeekBounds() {

        LocalDate weekStart = LocalDate.of(2026, 2, 2);

        when(repository.findByStudentGroups_CodeAndStartAtBetween(
                StudentGroupCode.G1S1A,
                weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                weekStart.plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant()
        )).thenReturn(List.of());

        service.getEventsForGroupAndWeek(StudentGroupCode.G1S1A, weekStart);

        ArgumentCaptor<Instant> startCaptor = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> endCaptor = ArgumentCaptor.forClass(Instant.class);

        verify(repository).findByStudentGroups_CodeAndStartAtBetween(
                org.mockito.ArgumentMatchers.eq(StudentGroupCode.G1S1A),
                startCaptor.capture(),
                endCaptor.capture()
        );

        Instant expectedStart = weekStart.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant expectedEnd = weekStart.plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant();

        assertEquals(expectedStart, startCaptor.getValue());
        assertEquals(expectedEnd, endCaptor.getValue());
    }

    @Test
    @DisplayName("Should map timetable event to DTO with sorted fields")
    void shouldMapTimetableEventToDtoWithSortedFields() {

        TimetableEvent event = new TimetableEvent();
        event.setId(10L);
        event.setIcsUid("ics-10");
        event.setSummary("Course");
        event.setStartAt(Instant.parse("2026-02-02T08:00:00Z"));
        event.setEndAt(Instant.parse("2026-02-02T10:00:00Z"));

        Room locB = new Room();
        locB.setName("B201");
        Room locA = new Room();
        locA.setName("A101");
        event.setRooms(Set.of(locB, locA));

        Teacher teacherB = new Teacher();
        teacherB.setFirstName("Bob");
        teacherB.setLastName("Martin");
        Teacher teacherA = new Teacher();
        teacherA.setFirstName("Alice");
        teacherA.setLastName("Dupont");
        event.setTeachers(Set.of(teacherB, teacherA));

        StudentGroup groupB = new StudentGroup();
        groupB.setCode(StudentGroupCode.G1S1B);
        StudentGroup groupA = new StudentGroup();
        groupA.setCode(StudentGroupCode.G1S1A);
        event.setStudentGroups(Set.of(groupB, groupA));

        when(repository.findByStudentGroups_CodeAndStartAtBetween(
                org.mockito.ArgumentMatchers.eq(StudentGroupCode.G1S1A),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of(event));

        List<TimetableEventDto> result = service.getEventsForGroupAndWeek(
                StudentGroupCode.G1S1A,
                LocalDate.of(2026, 2, 2)
        );

        assertEquals(1, result.size());
        TimetableEventDto dto = result.get(0);
        assertEquals("ics-10", dto.icsUid());
        assertEquals(List.of("A101", "B201"), dto.rooms());
        assertEquals(List.of("Alice Dupont", "Bob Martin"), dto.teachers());
        assertEquals(List.of("G1S1A", "G1S1B"), dto.studentGroups());
    }

    @Test
    @DisplayName("Should format teacher names without nulls")
    void shouldFormatTeacherNamesWithoutNulls() {

        TimetableEvent event = new TimetableEvent();
        event.setId(11L);
        event.setIcsUid("ics-11");
        event.setSummary("Course");
        event.setStartAt(Instant.parse("2026-02-02T08:00:00Z"));
        event.setEndAt(Instant.parse("2026-02-02T10:00:00Z"));

        Teacher teacher = new Teacher();
        teacher.setFirstName(null);
        teacher.setLastName("Dupont");
        event.setTeachers(Set.of(teacher));
        event.setRooms(Set.of());
        event.setStudentGroups(Set.of());

        when(repository.findByStudentGroups_CodeAndStartAtBetween(
                org.mockito.ArgumentMatchers.eq(StudentGroupCode.G1S1A),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of(event));

        List<TimetableEventDto> result = service.getEventsForGroupAndWeek(
                StudentGroupCode.G1S1A,
                LocalDate.of(2026, 2, 2)
        );

        assertEquals(List.of("Dupont"), result.get(0).teachers());
    }

    @Test
    @DisplayName("Should return empty list when repository returns none")
    void shouldReturnEmptyListWhenRepositoryReturnsNone() {

        when(repository.findByStudentGroups_CodeAndStartAtBetween(
                org.mockito.ArgumentMatchers.eq(StudentGroupCode.G1S1A),
                any(Instant.class),
                any(Instant.class)
        )).thenReturn(List.of());

        List<TimetableEventDto> result = service.getEventsForGroupAndWeek(
                StudentGroupCode.G1S1A,
                LocalDate.of(2026, 2, 2)
        );

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Should query repository by teacher when teacher id is provided")
    void shouldQueryRepositoryByTeacherWhenTeacherIdIsProvided() {

        Instant start = Instant.parse("2026-02-02T00:00:00Z");
        Instant end = Instant.parse("2026-02-09T00:00:00Z");

        when(repository.findDistinctByTeachers_IdAndStartAtBetween(5L, start, end))
                .thenReturn(List.of());

        service.getEventsBetweenDates(start, end, 5L, null);

        verify(repository).findDistinctByTeachers_IdAndStartAtBetween(5L, start, end);
    }

    @Test
    @DisplayName("Should query repository by room when room id is provided")
    void shouldQueryRepositoryByRoomWhenRoomIdIsProvided() {

        Instant start = Instant.parse("2026-02-02T00:00:00Z");
        Instant end = Instant.parse("2026-02-09T00:00:00Z");

        when(repository.findDistinctByRoomIdAndOverlappingDates(3L, start, end))
                .thenReturn(List.of());

        service.getEventsBetweenDates(start, end, null, 3L);

        verify(repository).findDistinctByRoomIdAndOverlappingDates(3L, start, end);
    }
}
