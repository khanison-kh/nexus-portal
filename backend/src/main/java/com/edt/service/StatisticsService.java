package com.edt.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.edt.dto.RoomUsageStatsDto;
import com.edt.model.entity.Room.Room;
import com.edt.model.entity.Room.RoomType;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.repository.RoomRepository;
import com.edt.repository.TimetableEventRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final TimetableEventRepository timetableEventRepository;
    private final RoomRepository roomRepository;

    public List<RoomUsageStatsDto> getRoomUsageStats(LocalDate startDate, LocalDate endDate) {
        Instant start = startDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant end = endDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        List<Room> allRooms = roomRepository.findAll();
        Map<RoomType, Long> roomCountByType = allRooms.stream()
            .collect(Collectors.groupingBy(
                room -> room.getType(),
                Collectors.counting()
            ));

        long workingDays = 0;
        LocalDate current = startDate;
        while (!current.isAfter(endDate)) {
            if (current.getDayOfWeek().getValue() <= 5) {
                workingDays++;
            }
            current = current.plusDays(1);
        }

        long totalSlotsPerRoom = workingDays * 4;

        List<TimetableEvent> events = timetableEventRepository.findByStartAtBetween(start, end);

        Map<RoomType, Set<String>> usedSlotsByType = new HashMap<>();
        for (RoomType type : RoomType.values()) {
            usedSlotsByType.put(type, new HashSet<>());
        }

        for (TimetableEvent event : events) {
            for (Room room : event.getRooms()) {
                RoomType type = resolveRoomType(room.getType());
                ZonedDateTime eventStart = event.getStartAt().atZone(ZoneId.systemDefault());
                ZonedDateTime eventEnd = event.getEndAt().atZone(ZoneId.systemDefault());
                LocalDate eventDate = eventStart.toLocalDate();

                List<Integer> occupiedSlots = getOccupiedSlots(eventStart, eventEnd);
                for (int slotIndex : occupiedSlots) {
                    String slotKey = room.getId() + "-" + eventDate.toString() + "-" + slotIndex;
                    usedSlotsByType.get(type).add(slotKey);
                }
            }
        }

        List<RoomUsageStatsDto> stats = new ArrayList<>();
        int totalSchoolRooms = allRooms.size();
        int totalSchoolSlots = (int) (totalSlotsPerRoom * totalSchoolRooms);

        for (Map.Entry<RoomType, Long> entry : roomCountByType.entrySet()) {
            RoomType type = entry.getKey();
            int usedSlots = usedSlotsByType.get(type).size();
            double percentage = totalSchoolSlots > 0 ? Math.round(((double) usedSlots / totalSchoolSlots * 100) * 100.0) / 100.0 : 0.0;

            stats.add(new RoomUsageStatsDto(type.name(), totalSchoolSlots, usedSlots, percentage));
        }

        return stats;
    }

    private RoomType resolveRoomType(RoomType roomType) {
        return roomType != null ? roomType : RoomType.OTHER;
    }

    private List<Integer> getOccupiedSlots(ZonedDateTime start, ZonedDateTime end) {
        List<Integer> slots = new ArrayList<>();
        double startTime = start.getHour() + start.getMinute() / 60.0;
        double endTime = end.getHour() + end.getMinute() / 60.0;

        // Slot 0: 8h-10h
        if (startTime < 10.0 && endTime > 8.0) slots.add(0);
        // Slot 1: 10h-12h
        if (startTime < 12.0 && endTime > 10.0) slots.add(1);

        // Slot 2: Early afternoon. Core time is 14h00-15h30.
        // This safely captures both 13h30-15h30 and 14h00-16h00 schedules
        // without spilling into the late afternoon slot.
        if (startTime < 15.5 && endTime > 14.0) slots.add(2);

        // Slot 3: Late afternoon. Core time is 16h00-17h30.
        // This safely captures both 15h30-17h30 and 16h00-18h00 schedules.
        if (startTime < 17.5 && endTime > 16.0) slots.add(3);

        return slots;
    }
}
