package com.edt.service;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.edt.dto.IndividualRoomUsageStatsDto;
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

    private static final int SLOTS_PER_DAY = 4;
    // Standard slot boundaries (decimal hours)
    private static final double SLOT_1_START = 8.0;   // 08:00
    private static final double SLOT_1_END = 10.0;    // 10:00
    private static final double SLOT_2_START = 10.0;  // 10:00
    private static final double SLOT_2_END = 12.0;    // 12:00

    // Mid-week (Mon-Wed) afternoon slots
    private static final double MID_WEEK_SLOT_3_START = 14.0; // 14:00
    private static final double MID_WEEK_SLOT_3_END = 16.0;   // 16:00
    private static final double MID_WEEK_SLOT_4_START = 16.0; // 16:00
    private static final double MID_WEEK_SLOT_4_END = 18.0;   // 18:00

    // Thu/Fri afternoon slots
    private static final double THUFRI_SLOT_3_START = 13.5; // 13:30
    private static final double THUFRI_SLOT_3_END = 15.5;   // 15:30
    private static final double THUFRI_SLOT_4_START = 15.5; // 15:30
    private static final double THUFRI_SLOT_4_END = 17.5;   // 17:30

    private record RoomSlot(Long roomId, LocalDate eventDate, int slotIndex) {}
    private record RoomTypeSlot(RoomType roomType, Long roomId, LocalDate eventDate, int slotIndex) {}

    /**
     * Calculates the aggregated usage statistics for each room type (e.g., STANDARD, COMPUTER) over a given period.
     */
    public List<RoomUsageStatsDto> getRoomUsageStats(final LocalDate periodStartDate, final LocalDate periodEndDate) {
        final Instant searchStartInstant = periodStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        final Instant searchEndInstant = periodEndDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        final List<Room> availableRooms = roomRepository.findAll();
        final Map<RoomType, Long> roomCountByRoomType = availableRooms.stream()
                .collect(Collectors.groupingBy(
                        room -> resolveRoomType(room.getType()),
                        Collectors.counting()
                ));

        final long totalWorkingDays = calculateWorkingDaysBetween(periodStartDate, periodEndDate);
        final long totalSlotsPerSingleRoom = totalWorkingDays * SLOTS_PER_DAY;
        final long totalPossibleSlotsForSchool = totalSlotsPerSingleRoom * availableRooms.size();

        final List<TimetableEvent> scheduledEvents = timetableEventRepository.findByStartAtBetween(searchStartInstant, searchEndInstant);

        final Set<RoomTypeSlot> occupiedRoomTypeSlots = scheduledEvents.stream()
                .flatMap(this::extractRoomTypeSlotsFromEvent)
                .collect(Collectors.toUnmodifiableSet());

        final Map<RoomType, Long> usedSlotsCountByRoomType = occupiedRoomTypeSlots.stream()
                .collect(Collectors.groupingBy(RoomTypeSlot::roomType, Collectors.counting()));

        return roomCountByRoomType.entrySet().stream()
                .map(entry -> {
                    final RoomType roomType = entry.getKey();
                    final long usedSlotsForType = usedSlotsCountByRoomType.getOrDefault(roomType, 0L);
                    final double usagePercentage = calculateUsagePercentage(usedSlotsForType, totalPossibleSlotsForSchool);

                    return new RoomUsageStatsDto(roomType.name(), (int) totalPossibleSlotsForSchool, (int) usedSlotsForType, usagePercentage);
                })
                .toList();
    }

    /**
     * Calculates the usage statistics for each individual room over a given period.
     */
    public List<IndividualRoomUsageStatsDto> getIndividualRoomUsageStats(final LocalDate periodStartDate, final LocalDate periodEndDate) {
        final Instant searchStartInstant = periodStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant();
        final Instant searchEndInstant = periodEndDate.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        final List<Room> availableRooms = roomRepository.findAll();

        final long totalWorkingDays = calculateWorkingDaysBetween(periodStartDate, periodEndDate);
        final int totalSlotsPerSingleRoom = (int) (totalWorkingDays * SLOTS_PER_DAY);

        final List<TimetableEvent> scheduledEvents = timetableEventRepository.findByStartAtBetween(searchStartInstant, searchEndInstant);

        final Set<RoomSlot> occupiedRoomSlots = scheduledEvents.stream()
                .flatMap(this::extractRoomSlotsFromEvent)
                .collect(Collectors.toUnmodifiableSet());

        final Map<Long, Long> usedSlotsCountByRoomId = occupiedRoomSlots.stream()
                .collect(Collectors.groupingBy(RoomSlot::roomId, Collectors.counting()));

        return availableRooms.stream()
                .map(room -> {
                    final long usedSlotsForRoom = usedSlotsCountByRoomId.getOrDefault(room.getId(), 0L);
                    final double usagePercentage = calculateUsagePercentage(usedSlotsForRoom, totalSlotsPerSingleRoom);

                    return new IndividualRoomUsageStatsDto(
                            room.getId(),
                            room.getName(),
                            resolveRoomType(room.getType()).name(),
                            totalSlotsPerSingleRoom,
                            (int) usedSlotsForRoom,
                            usagePercentage
                    );
                })
                .toList();
    }

    /**
     * Extracts the occupied slots for each room type from a given timetable event.
     */
    private Stream<RoomTypeSlot> extractRoomTypeSlotsFromEvent(final TimetableEvent event) {
        final ZonedDateTime eventStartDateTime = event.getStartAt().atZone(ZoneId.systemDefault());
        final ZonedDateTime eventEndDateTime = event.getEndAt().atZone(ZoneId.systemDefault());
        final LocalDate eventDate = eventStartDateTime.toLocalDate();
        final List<Integer> occupiedSlotIndices = determineOccupiedSlotIndices(eventStartDateTime, eventEndDateTime);

        return event.getRooms().stream()
                .flatMap(room -> {
                    final RoomType resolvedType = resolveRoomType(room.getType());
                    return occupiedSlotIndices.stream()
                            .map(slotIndex -> new RoomTypeSlot(resolvedType, room.getId(), eventDate, slotIndex));
                });
    }

    /**
     * Extracts the occupied slots for each individual room from a given timetable event.
     */
    private Stream<RoomSlot> extractRoomSlotsFromEvent(final TimetableEvent event) {
        final ZonedDateTime eventStartDateTime = event.getStartAt().atZone(ZoneId.systemDefault());
        final ZonedDateTime eventEndDateTime = event.getEndAt().atZone(ZoneId.systemDefault());
        final LocalDate eventDate = eventStartDateTime.toLocalDate();
        final List<Integer> occupiedSlotIndices = determineOccupiedSlotIndices(eventStartDateTime, eventEndDateTime);

        return event.getRooms().stream()
                .flatMap(room -> occupiedSlotIndices.stream()
                        .map(slotIndex -> new RoomSlot(room.getId(), eventDate, slotIndex)));
    }

    /**
     * Calculates the total number of working days (Monday to Friday) between two dates.
     */
    private long calculateWorkingDaysBetween(final LocalDate startDate, final LocalDate endDate) {
        return startDate.datesUntil(endDate.plusDays(1))
                .filter(this::isWorkingDay)
                .count();
    }

    /**
     * Checks if a given date is a working day (not Saturday or Sunday).
     */
    private boolean isWorkingDay(final LocalDate date) {
        final DayOfWeek dayOfWeek = date.getDayOfWeek();
        return dayOfWeek != DayOfWeek.SATURDAY && dayOfWeek != DayOfWeek.SUNDAY;
    }

    /**
     * Resolves the room type, defaulting to OTHER if null.
     */
    private RoomType resolveRoomType(final RoomType roomType) {
        return Optional.ofNullable(roomType).orElse(RoomType.OTHER);
    }

    /**
     * Calculates the usage percentage based on used and total possible slots.
     */
    private double calculateUsagePercentage(final long usedSlots, final long totalPossibleSlots) {
        if (totalPossibleSlots <= 0) {
            return 0.0;
        }
        return ((double) usedSlots / totalPossibleSlots) * 100.0;
    }

    /**
     * Determines which of the 4 daily slots (0-3) are occupied by an event based on its start and end times.
     */
    private List<Integer> determineOccupiedSlotIndices(final ZonedDateTime startDateTime, final ZonedDateTime endDateTime) {
        final List<Integer> occupiedSlots = new ArrayList<>();
        final double startHourDecimal = toDecimalHour(startDateTime);
        final double endHourDecimal = toDecimalHour(endDateTime);

        // morning slots are the same every day
        if (startHourDecimal < SLOT_1_END && endHourDecimal > SLOT_1_START) {
            occupiedSlots.add(0);
        }
        if (startHourDecimal < SLOT_2_END && endHourDecimal > SLOT_2_START) {
            occupiedSlots.add(1);
        }

        // decide afternoon slot boundaries based on day of week
        final DayOfWeek dow = startDateTime.getDayOfWeek();
        final boolean isThuOrFri = dow == DayOfWeek.THURSDAY || dow == DayOfWeek.FRIDAY;

        if (isThuOrFri) {
            if (startHourDecimal < THUFRI_SLOT_3_END && endHourDecimal > THUFRI_SLOT_3_START) {
                occupiedSlots.add(2);
            }
            if (startHourDecimal < THUFRI_SLOT_4_END && endHourDecimal > THUFRI_SLOT_4_START) {
                occupiedSlots.add(3);
            }
        } else {
            if (startHourDecimal < MID_WEEK_SLOT_3_END && endHourDecimal > MID_WEEK_SLOT_3_START) {
                occupiedSlots.add(2);
            }
            if (startHourDecimal < MID_WEEK_SLOT_4_END && endHourDecimal > MID_WEEK_SLOT_4_START) {
                occupiedSlots.add(3);
            }
        }

        return List.copyOf(occupiedSlots);
    }

    /** Convert a ZonedDateTime to decimal hour including minutes, seconds and nanos. */
    private double toDecimalHour(final ZonedDateTime dt) {
        return dt.getHour() + (dt.getMinute() / 60.0) + (dt.getSecond() / 3600.0) + (dt.getNano() / 3_600_000_000_000.0);
    }
}
