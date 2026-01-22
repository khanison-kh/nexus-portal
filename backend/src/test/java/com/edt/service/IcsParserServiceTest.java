package com.edt.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.edt.service.IcsParserService.ParsedEvent;

class IcsParserServiceTest {

    private IcsParserService parser;

    @BeforeEach
    void setUp() {
        parser = new IcsParserService();
    }

    private List<ParsedEvent> parseIcs(String icsContent) throws IOException {
        return parser.parse(new ByteArrayInputStream(icsContent.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    @DisplayName("Should parse event with all fields")
    void shouldParseEventWithAllFields() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:ADE6050726f6a6574323032352d323032362d32373535312d302d30
            SUMMARY:R5.03 Communication TPB
            LOCATION:040
            DTSTART:20250922T080000Z
            DTEND:20250922T100000Z
            DESCRIPTION:\\n1755942384000\\nBUT3 RA2B\\nMARTIN DUPONT\\n\\n(Exporté le:09/01/2026 11:11)\\n
            END:VEVENT
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        assertEquals(1, events.size());
        ParsedEvent event = events.get(0);
        assertEquals("ADE6050726f6a6574323032352d323032362d32373535312d302d30", event.icsUid());
        assertEquals("R5.03 Communication TPB", event.summary());
        assertEquals(List.of("040"), event.locations());
        assertEquals(Instant.parse("2025-09-22T08:00:00Z"), event.startAt());
        assertEquals(Instant.parse("2025-09-22T10:00:00Z"), event.endAt());
        assertEquals(List.of("MARTIN DUPONT"), event.teachers());
        assertEquals(List.of("BUT3 RA2B"), event.studentGroups());
    }

    @Test
    @DisplayName("Should extract multiple teachers and student groups")
    void shouldExtractMultipleTeachersAndGroups() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:test-1
            SUMMARY:Exam
            DTSTART:20251210T130000Z
            DTEND:20251210T150000Z
            DESCRIPTION:\\nBUT3 RA2A\\nBUT3 RA2B\\nMARTIN DUPONT\\nJOHN DOE\\n\\n(Exporté le:09/01/2026)\\n
            END:VEVENT
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        ParsedEvent event = events.get(0);
        assertEquals(List.of("MARTIN DUPONT", "JOHN DOE"), event.teachers());
        assertEquals(List.of("BUT3 RA2A", "BUT3 RA2B"), event.studentGroups());
    }

    @Test
    @DisplayName("Should handle missing optional fields")
    void shouldHandleMissingOptionalFields() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:test-1
            SUMMARY:Test
            DTSTART:20250922T080000Z
            DTEND:20250922T100000Z
            END:VEVENT
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        ParsedEvent event = events.get(0);
        assertTrue(event.locations().isEmpty());
        assertTrue(event.teachers().isEmpty());
        assertTrue(event.studentGroups().isEmpty());
    }

    @Test
    @DisplayName("Should return empty list for empty calendar")
    void shouldReturnEmptyListForEmptyCalendar() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        assertTrue(events.isEmpty());
    }

    @Test
    @DisplayName("Should parse multiple locations")
    void shouldParseMultipleLocations() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:test-1
            SUMMARY:R1.02 Web-DS
            LOCATION:H21\\,H20\\,S25
            DTSTART:20260113T150000Z
            DTEND:20260113T170000Z
            END:VEVENT
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        assertEquals(List.of("H21", "H20", "S25"), events.get(0).locations());
    }

    @Test
    @DisplayName("Should recognize all student group patterns")
    void shouldRecognizeAllStudentGroupPatterns() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:test-1
            SUMMARY:Test
            DTSTART:20260113T080000Z
            DTEND:20260113T100000Z
            DESCRIPTION:\\nG1S1A\\nG2S3B\\nBUT3 RA2A\\nBUT3DACS\\nASPE\\nASPE_A\\nLP DevOps\\nLPESSIR\\n
            END:VEVENT
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        assertEquals(
            List.of("G1S1A", "G2S3B", "BUT3 RA2A", "BUT3DACS", "ASPE", "ASPE_A", "LP DevOps", "LPESSIR"),
            events.get(0).studentGroups()
        );
        assertTrue(events.get(0).teachers().isEmpty());
    }

    @Test
    @DisplayName("Should parse multiple events from one calendar")
    void shouldParseMultipleEvents() throws Exception {
        String ics = """
            BEGIN:VCALENDAR
            VERSION:2.0
            BEGIN:VEVENT
            UID:event-1
            SUMMARY:Morning class
            DTSTART:20260113T080000Z
            DTEND:20260113T100000Z
            END:VEVENT
            BEGIN:VEVENT
            UID:event-2
            SUMMARY:Afternoon class
            DTSTART:20260113T140000Z
            DTEND:20260113T160000Z
            END:VEVENT
            END:VCALENDAR
            """;

        List<ParsedEvent> events = parseIcs(ics);

        assertEquals(2, events.size());
        assertEquals("event-1", events.get(0).icsUid());
        assertEquals("Morning class", events.get(0).summary());
        assertEquals("event-2", events.get(1).icsUid());
        assertEquals("Afternoon class", events.get(1).summary());
    }
}
