package com.edt.service;

import java.io.IOException;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.edt.model.entity.Room.Room;
import com.edt.model.entity.Room.RoomType;
import com.edt.model.entity.academics.StudentGroup;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.model.enums.StudentGroupCode;
import com.edt.repository.RoomRepository;
import com.edt.repository.StudentGroupRepository;
import com.edt.repository.TeacherRepository;
import com.edt.repository.TimetableEventRepository;
import com.edt.service.IcsParserService.ParsedEvent;
import com.edt.utils.RoomTypeResolver;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IcsSynchronizationService {

    private final IcsParserService icsParserService;
    private final TimetableEventRepository timetableEventRepository;
    private final RoomRepository roomRepository;
    private final TeacherRepository teacherRepository;
    private final StudentGroupRepository studentGroupRepository;

    @org.springframework.beans.factory.annotation.Value("${edt.ics.groups-url}")
    private String groupsIcsUrl;

    @org.springframework.beans.factory.annotation.Value("${edt.ics.rooms-url}")
    private String roomsIcsUrl;

    /**
     * Scheduled task to sync ICS data. Rate configured in application.properties.
     * Runs in background.
     */
    @Scheduled(fixedRateString = "${edt.ics.sync-rate}")
    @Async
    public void scheduledSync() {
        log.info("Starting global ICS synchronization...");
        try {
            log.info("Syncing Student Groups...");
            syncFromUrl(groupsIcsUrl);

            log.info("Syncing Rooms...");
            syncFromUrl(roomsIcsUrl);

            log.info("Global ICS synchronization completed.");
        } catch (Exception e) {
            log.error("Failed to sync global ICS", e);
        }
    }



    @Transactional
    public void syncFromUrl(String url) throws IOException {
        List<ParsedEvent> parsedEvents = icsParserService.parseFromUrl(url);
        log.info("Fetched {} events from ICS. Processing...", parsedEvents.size());
        Map<String, Teacher> teacherLookup = buildTeacherLookup();

        for (ParsedEvent parsed : parsedEvents) {
            try {
                processEvent(parsed, teacherLookup);
            } catch (Exception e) {
                log.warn("Error processing event {}: {}", parsed.icsUid(), e.getMessage());
            }
        }
    }

    private void processEvent(ParsedEvent parsed, Map<String, Teacher> teacherLookup) {
        TimetableEvent event = timetableEventRepository.findByIcsUid(parsed.icsUid())
                .orElseGet(() -> {
                    TimetableEvent newEvent = new TimetableEvent();
                    newEvent.setIcsUid(parsed.icsUid());
                    return newEvent;
                });

        event.setSummary(parsed.summary());
        event.setStartAt(parsed.startAt());
        event.setEndAt(parsed.endAt());

        // Resolve Rooms
        Set<Room> rooms = new HashSet<>();
        if (parsed.rooms() != null) {
            for (String roomName : parsed.rooms()) {
                if (roomName == null || roomName.isBlank()) continue;
                Room room = roomRepository.findByName(roomName)
                        .orElseGet(() -> {
                            Room newRoom = new Room();
                            newRoom.setName(roomName);
                            newRoom.setType(RoomTypeResolver.resolveRoomType(roomName));
                            return roomRepository.save(newRoom);
                        });

                RoomType resolvedType = RoomTypeResolver.resolveRoomType(roomName);
                if (room.getType() != resolvedType) {
                    room.setType(resolvedType);
                    room = roomRepository.save(room);
                }
                rooms.add(room);
            }
        }
        event.setRooms(rooms);

        // Resolve Teachers — lookup by full name (lastName stores "NOM PRENOM"), no auto-creation
        Set<Teacher> teachers = new HashSet<>();
        if (parsed.teachers() != null) {
            for (String teacherName : parsed.teachers()) {
                if (teacherName == null || teacherName.isBlank()) continue;
                Teacher teacher = resolveTeacher(teacherName, teacherLookup);
                if (teacher != null) {
                    teachers.add(teacher);
                } else {
                    log.debug("Teacher not found in DB, skipping: '{}'", teacherName.trim());
                }
            }
        }
        event.setTeachers(teachers);

        // Resolve Student Groups — lookup by enum code, no auto-creation (unchanged)
        Set<StudentGroup> groups = new HashSet<>();
        if (parsed.studentGroups() != null) {
            for (String groupStr : parsed.studentGroups()) {
                String normalized = normalizeGroupCode(groupStr);
                try {
                    StudentGroupCode code = StudentGroupCode.valueOf(normalized);
                    studentGroupRepository.findByCode(code).ifPresent(groups::add);
                } catch (IllegalArgumentException e) {
                    log.debug("Unknown student group code: {}", normalized);
                }
            }
        }
        event.setStudentGroups(groups);

        timetableEventRepository.save(event);
    }

    private Map<String, Teacher> buildTeacherLookup() {
        Map<String, Teacher> lookup = new HashMap<>();
        for (Teacher teacher : teacherRepository.findAll()) {
            String firstName = teacher.getFirstName() != null ? teacher.getFirstName().trim() : "";
            String lastName = teacher.getLastName() != null ? teacher.getLastName().trim() : "";

            putTeacherKey(lookup, lastName + " " + firstName, teacher);
            putTeacherKey(lookup, firstName + " " + lastName, teacher);
            putTeacherKey(lookup, lastName, teacher);

            if (lastName.contains(" ")) {
                String[] parts = lastName.split("\\s+");
                if (parts.length >= 2) {
                    putTeacherKey(lookup, parts[0] + " " + parts[1], teacher);
                    putTeacherKey(lookup, parts[1] + " " + parts[0], teacher);
                }
            }
        }
        return lookup;
    }

    private Teacher resolveTeacher(String rawTeacherName, Map<String, Teacher> teacherLookup) {
        String normalized = normalizeTeacherKey(rawTeacherName);
        if (normalized.isEmpty()) {
            return null;
        }
        return teacherLookup.get(normalized);
    }

    private void putTeacherKey(Map<String, Teacher> lookup, String candidate, Teacher teacher) {
        String key = normalizeTeacherKey(candidate);
        if (!key.isEmpty() && !lookup.containsKey(key)) {
            lookup.put(key, teacher);
        }
    }

    private String normalizeTeacherKey(String input) {
        if (input == null) {
            return "";
        }
        String value = input.trim().replaceAll("\\s+", " ");
        if (value.isEmpty()) {
            return "";
        }
        String noDiacritics = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return noDiacritics.toLowerCase(Locale.ROOT);
    }


    /**
     * One-time discovery method to map ADE IDs to database entities.
     * Parses the global URLs to extract IDs, then fetches each feed to identify the resource.
     */
    @Async
    public void discoverResources() {
        log.info("Starting ADE Resource Discovery...");

        // 1. Discover Student Groups
        discoverStudentGroups();

        // 2. Discover Rooms
        discoverRooms();

        log.info("ADE Resource Discovery Completed.");
    }

    private void discoverStudentGroups() {
        List<String> ids = extractIdsFromUrl(groupsIcsUrl);
        log.info("Found {} potential Student Group IDs. Analyzing...", ids.size());

        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr);
                String url = String.format("https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=%d&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01", id);

                List<ParsedEvent> events = icsParserService.parseFromUrl(url);

                // Frequency analysis to find the dominant group
                Map<String, Integer> groupFrequency = new HashMap<>();
                for (ParsedEvent event : events) {
                    if (event.studentGroups() != null) {
                        for (String g : event.studentGroups()) {
                            groupFrequency.merge(g, 1, Integer::sum);
                        }
                    }
                }

                groupFrequency.entrySet().stream()
                    .max(java.util.Map.Entry.comparingByValue())
                    .ifPresent(entry -> {
                         String groupName = entry.getKey();
                         String normalized = normalizeGroupCode(groupName);
                         try {
                             StudentGroupCode code = StudentGroupCode.valueOf(normalized);
                             StudentGroup group = studentGroupRepository.findByCode(code)
                                 .orElseGet(() -> {
                                     StudentGroup newGroup = new StudentGroup();
                                     newGroup.setCode(code);
                                     newGroup.setAdeResourceId(id);
                                     return studentGroupRepository.save(newGroup);
                                 });

                             if (group.getAdeResourceId() == null || !group.getAdeResourceId().equals(id)) {
                                 group.setAdeResourceId(id);
                                 studentGroupRepository.save(group);
                                 log.info("Mapped ID {} to Group {}", id, groupName);
                             }
                         } catch (IllegalArgumentException e) {
                             log.warn("Unknown group code: {}", normalized);
                         }
                    });

                // Politeness delay
                Thread.sleep(200);

            } catch (Exception e) {
                log.error("Error analyzing Group ID {}", idStr, e);
            }
        }
    }

    private void discoverRooms() {
        List<String> ids = extractIdsFromUrl(roomsIcsUrl);
        log.info("Found {} potential Room IDs. Analyzing...", ids.size());

        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr);
                String url = String.format("https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=%d&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01", id);

                List<ParsedEvent> events = icsParserService.parseFromUrl(url);

                Map<String, Integer> roomFrequency = new HashMap<>();
                for (ParsedEvent event : events) {
                    if (event.rooms() != null) {
                        for (String room : event.rooms()) {
                            if (room != null && !room.isBlank()) {
                                roomFrequency.merge(room, 1, Integer::sum);
                            }
                        }
                    }
                }

                roomFrequency.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .ifPresent(entry -> {
                        String locName = entry.getKey();
                        Room room = roomRepository.findByName(locName)
                                .orElseGet(() -> {
                                    Room newRoom = new Room();
                                    newRoom.setName(locName);
                                    newRoom.setType(RoomTypeResolver.resolveRoomType(locName));
                                    return roomRepository.save(newRoom);
                                });

                        RoomType resolvedType = RoomTypeResolver.resolveRoomType(locName);
                        if (room.getType() != resolvedType) {
                            room.setType(resolvedType);
                        }

                        if (room.getAdeResourceId() == null || !room.getAdeResourceId().equals(id)) {
                             room.setAdeResourceId(id);
                        }

                        if (room.getType() == resolvedType
                            && room.getAdeResourceId() != null
                            && room.getAdeResourceId().equals(id)) {
                            return;
                        }

                        roomRepository.save(room);
                        log.info("Mapped ID {} to Room {} with type {}", id, locName, resolvedType);
                    });

                Thread.sleep(200);

            } catch (Exception e) {
                log.error("Error analyzing Location ID {}", idStr, e);
            }
        }

        // Export the discovered mappings
        exportMappings();
        log.info("ADE Resource Discovery Completed.");
    }

    private void exportMappings() {
        try {
            // Export to a separate 'exports' directory to avoid triggering DevTools restarts
            java.nio.file.Path exportDir = java.nio.file.Paths.get("exports");
            if (!java.nio.file.Files.exists(exportDir)) {
                 java.nio.file.Files.createDirectories(exportDir);
            }

            // 1. Export Student Groups
            List<String> groupsLines = studentGroupRepository.findAll().stream()
                    .filter(g -> g.getAdeResourceId() != null)
                    .map(g -> g.getCode() + " : " + g.getAdeResourceId())
                    .collect(java.util.stream.Collectors.toList());
            java.nio.file.Files.write(exportDir.resolve("groups_ids.txt"), groupsLines, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);

            // 2. Export Rooms
            List<String> roomLines = roomRepository.findAll().stream()
                    .filter(r -> r.getAdeResourceId() != null)
                    .map(r -> r.getName() + " : " + r.getAdeResourceId())
                    .collect(java.util.stream.Collectors.toList());
            java.nio.file.Files.write(exportDir.resolve("rooms_ids.txt"), roomLines, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);

            // 3. Export Teachers (Existing)
            List<String> teacherLines = teacherRepository.findAll().stream()
                    .map(t -> t.getLastName() + " " + t.getFirstName())
                    .collect(java.util.stream.Collectors.toList());
            java.nio.file.Files.write(exportDir.resolve("teachers_list.txt"), teacherLines, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);

            log.info("Exported mappings to {}", exportDir.toAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to export mappings", e);
        }
    }

    private List<String> extractIdsFromUrl(String url) {
        try {
            // Primitive parsing: Extract content of "resources=..." parameter
            int start = url.indexOf("resources=");
            if (start == -1) return List.of();
            start += "resources=".length();

            int end = url.indexOf("&", start);
            if (end == -1) end = url.length();

            String idsStr = url.substring(start, end);
            return List.of(idsStr.split(","));
        } catch (Exception e) {
            log.error("Failed to extract IDs from URL", e);
            return List.of();
        }
    }

    private String normalizeGroupCode(String raw) {
        String normalized = raw == null ? "" : raw.replace(" ", "").replace("_", "").toUpperCase();
        if (normalized.startsWith("BUT1") || normalized.startsWith("BUT2") || normalized.startsWith("BUT3")) {
            normalized = normalized.substring(4);
        }
        return normalized;
    }
}
