package com.edt.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import biweekly.Biweekly;
import biweekly.ICalendar;
import biweekly.component.VEvent;
import biweekly.property.DateEnd;
import biweekly.property.DateStart;
import biweekly.property.ValuedProperty;

/**
 * Service to parse ICS calendar files from ADE and extract timetable events using biweekly library.
 */
@Service
public class IcsParserService {

    /**
     * Regex that matches student group codes from ICS.
     * - G[1-5]... (G1S1, G2S3A,...)
     * - BUT3... (BUT3 RA2A, BUT3DACS,...)
     * - ASPE... (ASPE, ASPE_A, ASPE_B,...)
     * - LP DevOps, LPESSIR
     */
    private static final Pattern STUDENT_GROUP_ICS_PATTERN = Pattern.compile(
        "^(" +
        "G[1-5]\\s*\\w*" +
        "|BUT3\\s*\\w+" +
        "|ASPE\\w*" +
        "|LP\\s*DevOps" +
        "|LPESSIR" +
        ")$",
        Pattern.CASE_INSENSITIVE
    );

    private static final List<String> IGNORED_ICS_DESC_PREFIXES = List.of(
        "(Exporté",
        "Secrétariat",
        "Réservation",
        "LP Exploitation"
);

    /**
     * Parses an ICS file from a URL.
     */
    public List<ParsedEvent> parseFromUrl(String icsUrl) throws IOException {
        try (InputStream is = URI.create(icsUrl).toURL().openStream()) {
            return parse(is);
        }
    }

    /**
     * Parses an ICS file from an InputStream.
     */
    public List<ParsedEvent> parse(InputStream inputStream) throws IOException {
        ICalendar calendar = Biweekly.parse(inputStream).first();
        if (calendar == null) {
            return List.of();
        }

        List<ParsedEvent> events = new ArrayList<>();
        for (VEvent vevent : calendar.getEvents()) {
            events.add(mapToEvent(vevent));
        }
        return events;
    }

    /**
     * Maps a VEvent to a ParsedEvent DTO.
     */
    private ParsedEvent mapToEvent(VEvent vevent) {
        String description = getPropertyValue(vevent.getDescription());
        DescriptionData descData = parseDescription(description);

        return new ParsedEvent(
            getPropertyValue(vevent.getUid()),
            getPropertyValue(vevent.getSummary()),
            getInstant(vevent.getDateStart()),
            getInstant(vevent.getDateEnd()),
            parseLocation(getPropertyValue(vevent.getLocation())),
            descData.teachers,
            descData.studentGroups
        );
    }

    private String getPropertyValue(ValuedProperty<?> property) {
        return property != null ? property.getValue().toString() : null;
    }

    private Instant getInstant(DateStart dateStart) {
        return (dateStart != null && dateStart.getValue() != null)
                ? dateStart.getValue().toInstant()
                : null;
    }

    private Instant getInstant(DateEnd dateEnd) {
        return (dateEnd != null && dateEnd.getValue() != null)
                ? dateEnd.getValue().toInstant()
                : null;
    }

    /**
     * Parses the LOCATION field to extract locations.
     * Format examples in the ics files:
     * - LOCATION:H21\,H20\,S25
     * - LOCATION:S10
     */
    private List<String> parseLocation(String location) {
        if (location == null || location.isBlank()) {
            return List.of();
        }
        // Biweekly might leave escaped commas like "S21\,Amphi2"
        String unescaped = location.replace("\\,", ",");
        return List.of(unescaped.split(","));
    }

    /**
     * Parses the DESCRIPTION field to extract student groups and teachers.
     * Format examples:
     * - DESCRIPTION:\n\nBUT3 RA2B\nBUT3 RA2A\nTEACHER1\nTEACHER2\n\n(Exporté le:...)
     */
    private DescriptionData parseDescription(String description) {
        DescriptionData data = new DescriptionData();
        if (description == null || description.isBlank()) return data;

        for (String rawLine : description.lines().toList()) {
            String line = rawLine.trim();
            if (!(isIgnored(line))) {
                if (STUDENT_GROUP_ICS_PATTERN.matcher(line).matches()) {
                    data.studentGroups.add(line);
                } else {
                    data.teachers.add(line);
                }
            }
        }
        return data;
    }

    /**
     * Determines if a line from the DESCRIPTION should be ignored.
     */
    private boolean isIgnored(String line) {
        if (line.isBlank()) {
            return true;
        }
        if (isAllDigits(line)) {
            return true; // timestamps like 1755942377183
        }
        for (String prefix : IGNORED_ICS_DESC_PREFIXES) {
            if (line.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    private boolean isAllDigits(String s) {
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                return false;
            }
        }
        return !s.isEmpty();
    }

    /** Temporary mutable holder for description parsing */
    private static class DescriptionData {
        List<String> teachers = new ArrayList<>();
        List<String> studentGroups = new ArrayList<>();
    }

    /** Immutable DTO containing parsed data from a VEVENT. */
    public record ParsedEvent(
        String icsUid,
        String summary,
        Instant startAt,
        Instant endAt,
        List<String> locations,
        List<String> teachers,
        List<String> studentGroups
    ) {}
}
