package com.edt.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.edt.model.entity.academics.StudentGroup;
import com.edt.model.entity.academics.Teacher;
import com.edt.model.entity.location.Location;
import com.edt.model.entity.timetable.TimetableEvent;
import com.edt.model.enums.StudentGroupCode;
import com.edt.repository.LocationRepository;
import com.edt.repository.StudentGroupRepository;
import com.edt.repository.TeacherRepository;
import com.edt.repository.TimetableEventRepository;
import com.edt.service.IcsParserService.ParsedEvent;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class IcsSynchronizationService {

    private final IcsParserService icsParserService;
    private final TimetableEventRepository timetableEventRepository;
    private final LocationRepository locationRepository;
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

        for (ParsedEvent parsed : parsedEvents) {
            try {
                processEvent(parsed);
            } catch (Exception e) {
                log.warn("Error processing event {}: {}", parsed.icsUid(), e.getMessage());
            }
        }
    }

    private void processEvent(ParsedEvent parsed) {
        TimetableEvent event = timetableEventRepository.findByIcsUid(parsed.icsUid())
                .orElseGet(() -> {
                    TimetableEvent newEvent = new TimetableEvent();
                    newEvent.setIcsUid(parsed.icsUid());
                    return newEvent;
                });

        event.setSummary(parsed.summary());
        event.setStartAt(parsed.startAt());
        event.setEndAt(parsed.endAt());

        // Resolve Locations
        Set<Location> locations = new HashSet<>();
        if (parsed.locations() != null) {
            for (String locName : parsed.locations()) {
                if (locName == null || locName.isBlank()) continue;
                Location location = locationRepository.findByName(locName)
                        .orElseGet(() -> {
                            Location newLoc = new Location();
                            newLoc.setName(locName);
                            newLoc.setCapacity(0); // Default
                            return locationRepository.save(newLoc);
                        });
                locations.add(location);
            }
        }
        event.setLocations(locations);

        // Resolve Teachers
        Set<Teacher> teachers = new HashSet<>();
        if (parsed.teachers() != null) {
            for (String teacherName : parsed.teachers()) {
                 // Parse name into first and last
                 String normalized = teacherName == null ? "" : teacherName.trim().replaceAll("\\s+", " ");
                 String firstName = "";
                 String lastName = "";

                 if (!normalized.isEmpty()) {
                     String[] parts = normalized.split(" ");
                     if (parts.length == 1) {
                         lastName = parts[0];
                     } else {
                         firstName = parts[parts.length - 1];
                         lastName = String.join(" ", Arrays.copyOf(parts, parts.length - 1));
                     }
                 }

                 // Search by lastName only
                 List<Teacher> found = teacherRepository.findByLastNameIgnoreCase(lastName);
                 if (!found.isEmpty()) {
                     teachers.addAll(found);
                 } else {
                     // Auto-create teacher if not found
                     Teacher newTeacher = new Teacher();
                     newTeacher.setLastName(lastName);
                     newTeacher.setFirstName(firstName);
                     teachers.add(teacherRepository.save(newTeacher));
                     log.info("Auto-created new teacher: {}", teacherName);
                 }
            }
        }
        event.setTeachers(teachers);

        // Resolve Student Groups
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

    /**
     * One-time discovery method to map ADE IDs to database entities.
     * Parses the global URLs to extract IDs, then fetches each feed to identify the resource.
     */
    @Async
    public void discoverResources() {
        log.info("Starting ADE Resource Discovery...");

        // 1. Discover Student Groups
        discoverStudentGroups();

        // 2. Discover Locations
        discoverLocations();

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

    private void discoverLocations() {
        List<String> ids = extractIdsFromUrl(roomsIcsUrl);
        log.info("Found {} potential Room IDs. Analyzing...", ids.size());

        for (String idStr : ids) {
            try {
                int id = Integer.parseInt(idStr);
                String url = String.format("https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=%d&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01", id);

                List<ParsedEvent> events = icsParserService.parseFromUrl(url);

                Map<String, Integer> locFrequency = new HashMap<>();
                for (ParsedEvent event : events) {
                    if (event.locations() != null) {
                        for (String l : event.locations()) {
                            if (l != null && !l.isBlank()) {
                                locFrequency.merge(l, 1, Integer::sum);
                            }
                        }
                    }
                }

                locFrequency.entrySet().stream()
                    .max(Map.Entry.comparingByValue())
                    .ifPresent(entry -> {
                        String locName = entry.getKey();
                        Location location = locationRepository.findByName(locName)
                                .orElseGet(() -> {
                                    Location newLoc = new Location();
                                    newLoc.setName(locName);
                                    newLoc.setCapacity(0);
                                    return locationRepository.save(newLoc);
                                });

                        if (location.getAdeResourceId() == null || !location.getAdeResourceId().equals(id)) {
                             location.setAdeResourceId(id);
                             locationRepository.save(location);
                             log.info("Mapped ID {} to Location {}", id, locName);
                        }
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

            // 2. Export Locations
            List<String> locLines = locationRepository.findAll().stream()
                    .filter(l -> l.getAdeResourceId() != null)
                    .map(l -> l.getName() + " : " + l.getAdeResourceId())
                    .collect(java.util.stream.Collectors.toList());
            java.nio.file.Files.write(exportDir.resolve("locations_ids.txt"), locLines, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING);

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
