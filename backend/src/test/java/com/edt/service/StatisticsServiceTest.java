package com.edt.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.edt.dto.RoomUsageStatsDto;
import com.edt.model.entity.Room.Room;
import com.edt.model.entity.Room.RoomType;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.repository.RoomRepository;
import com.edt.repository.TimetableEventRepository;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {

    @Mock
    private TimetableEventRepository timetableEventRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private StatisticsService statisticsService;

    private Room room1;
    private Room room2;
    private Room room3;
    private Room room4;

    @BeforeEach
    void setUp() {
        room1 = new Room();
        room1.setId(1L);
        room1.setType(RoomType.COMPUTER);

        room2 = new Room();
        room2.setId(2L);
        room2.setType(RoomType.COMPUTER);

        room3 = new Room();
        room3.setId(3L);
        room3.setType(RoomType.STANDARD);

        room4 = new Room();
        room4.setId(4L);
        room4.setType(RoomType.OTHER);
    }

    private TimetableEvent createEvent(Instant start, Instant end, Room... rooms) {
        TimetableEvent event = new TimetableEvent();
        event.setStartAt(start);
        event.setEndAt(end);
        event.setRooms(Set.of(rooms));
        return event;
    }

    private Instant createInstant(LocalDate date, int hour, int minute) {
        return ZonedDateTime.of(date.getYear(), date.getMonthValue(), date.getDayOfMonth(), hour, minute, 0, 0, ZoneId.systemDefault()).toInstant();
    }

    @Test
    @DisplayName("Should return 0% usage when no events are scheduled")
    void testGetRoomUsageStats_NoEvents() {
        LocalDate startDate = LocalDate.of(2026, 2, 23);
        LocalDate endDate = LocalDate.of(2026, 2, 23);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3, room4));
        when(timetableEventRepository.findByStartAtBetween(any(), any())).thenReturn(Collections.emptyList());

        List<RoomUsageStatsDto> stats = statisticsService.getRoomUsageStats(startDate, endDate);

        assertEquals(3, stats.size());

        int expectedTotalSlots = 4 * 1 * 4; // 4 rooms * 1 working day * 4 slots per day
        RoomUsageStatsDto computerStats = stats.stream().filter(s -> s.roomType().equals("COMPUTER")).findFirst().get();
        assertEquals(expectedTotalSlots, computerStats.totalSlots());
        assertEquals(0, computerStats.usedSlots());
        assertEquals(0.0, computerStats.usagePercentage());
    }

    @Test
    @DisplayName("Should calculate correct percentage for a single event in one slot")
    void testGetRoomUsageStats_OneEventOneSlot() {
        LocalDate date = LocalDate.of(2026, 2, 23);
        Instant start = createInstant(date, 8, 0);
        Instant end = createInstant(date, 10, 0);

        TimetableEvent event = createEvent(start, end, room1);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3, room4));
        when(timetableEventRepository.findByStartAtBetween(any(), any())).thenReturn(List.of(event));

        List<RoomUsageStatsDto> stats = statisticsService.getRoomUsageStats(date, date);

        int expectedTotalSlots = 4 * 1 * 4; // 4 rooms * 1 working day * 4 slots per day
        RoomUsageStatsDto computerStats = stats.stream().filter(s -> s.roomType().equals("COMPUTER")).findFirst().get();
        assertEquals(1, computerStats.usedSlots());
        assertEquals((1.0 / expectedTotalSlots) * 100, computerStats.usagePercentage());
    }

    @Test
    @DisplayName("Should count multiple slots when an event spans across them")
    void testGetRoomUsageStats_EventSpanningMultipleSlots() {
        LocalDate date = LocalDate.of(2026, 2, 23);
        Instant start = createInstant(date, 9, 0);
        Instant end = createInstant(date, 11, 0);

        TimetableEvent event = createEvent(start, end, room3);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3, room4));
        when(timetableEventRepository.findByStartAtBetween(any(), any())).thenReturn(List.of(event));

        List<RoomUsageStatsDto> stats = statisticsService.getRoomUsageStats(date, date);

        int expectedTotalSlots = 4 * 1 * 4; // 4 rooms * 1 working day * 4 slots per day
        RoomUsageStatsDto standardStats = stats.stream().filter(s -> s.roomType().equals("STANDARD")).findFirst().get();
        assertEquals(2, standardStats.usedSlots());
        assertEquals((2.0 / expectedTotalSlots) * 100, standardStats.usagePercentage());
    }

    @Test
    @DisplayName("Should calculate correct percentages when one event uses multiple rooms")
    void testGetRoomUsageStats_MultipleRoomsSameEvent() {
        LocalDate date = LocalDate.of(2026, 2, 23);
        Instant start = createInstant(date, 14, 0);
        Instant end = createInstant(date, 15, 30);

        TimetableEvent event = createEvent(start, end, room1, room2, room3);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3, room4));
        when(timetableEventRepository.findByStartAtBetween(any(), any())).thenReturn(List.of(event));

        List<RoomUsageStatsDto> stats = statisticsService.getRoomUsageStats(date, date);

        int expectedTotalSlots = 4 * 1 * 4; // 4 rooms * 1 working day * 4 slots per day
        RoomUsageStatsDto computerStats = stats.stream().filter(s -> s.roomType().equals("COMPUTER")).findFirst().get();
        assertEquals(2, computerStats.usedSlots());
        assertEquals((2.0 / expectedTotalSlots) * 100, computerStats.usagePercentage());

        RoomUsageStatsDto standardStats = stats.stream().filter(s -> s.roomType().equals("STANDARD")).findFirst().get();
        assertEquals(1, standardStats.usedSlots());
        assertEquals((1.0 / expectedTotalSlots) * 100, standardStats.usagePercentage());
    }

    @Test
    @DisplayName("Should not double-count a room if multiple events occur in the same slot")
    void testGetRoomUsageStats_DuplicateEventsSameRoomSameSlot() {
        LocalDate date = LocalDate.of(2026, 2, 23);
        Instant start1 = createInstant(date, 8, 0);
        Instant end1 = createInstant(date, 9, 0);

        Instant start2 = createInstant(date, 9, 0);
        Instant end2 = createInstant(date, 10, 0);

        TimetableEvent event1 = createEvent(start1, end1, room1);
        TimetableEvent event2 = createEvent(start2, end2, room1);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3, room4));
        when(timetableEventRepository.findByStartAtBetween(any(), any())).thenReturn(Arrays.asList(event1, event2));

        List<RoomUsageStatsDto> stats = statisticsService.getRoomUsageStats(date, date);

        int expectedTotalSlots = 4 * 1 * 4; // 4 rooms * 1 working day * 4 slots per day
        RoomUsageStatsDto computerStats = stats.stream().filter(s -> s.roomType().equals("COMPUTER")).findFirst().get();
        assertEquals(1, computerStats.usedSlots());
        assertEquals((1.0 / expectedTotalSlots) * 100, computerStats.usagePercentage());
    }

    @Test
    @DisplayName("Should ignore weekends when calculating total available slots")
    void testGetRoomUsageStats_MultipleDaysWithWeekend() {
        LocalDate startDate = LocalDate.of(2026, 2, 20);
        LocalDate endDate = LocalDate.of(2026, 2, 23);

        Instant start = createInstant(startDate, 16, 0);
        Instant end = createInstant(startDate, 17, 30);

        TimetableEvent event = createEvent(start, end, room4);

        when(roomRepository.findAll()).thenReturn(Arrays.asList(room1, room2, room3, room4));
        when(timetableEventRepository.findByStartAtBetween(any(), any())).thenReturn(List.of(event));

        List<RoomUsageStatsDto> stats = statisticsService.getRoomUsageStats(startDate, endDate);

        int expectedTotalSlots = 4 * 2 * 4; // 4 rooms * 2 working days * 4 slots per day
        RoomUsageStatsDto otherStats = stats.stream().filter(s -> s.roomType().equals("OTHER")).findFirst().get();
        assertEquals(expectedTotalSlots, otherStats.totalSlots());
        assertEquals(1, otherStats.usedSlots());

        double expectedPercentage = Math.round(((1.0 / expectedTotalSlots) * 100) * 100.0) / 100.0;
        assertEquals(expectedPercentage, otherStats.usagePercentage());
    }
}
