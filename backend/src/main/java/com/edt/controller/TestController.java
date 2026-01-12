package com.edt.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import biweekly.ICalendar;
import biweekly.component.VEvent;
import biweekly.property.Summary;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final WebClient webClient = WebClient.create();

    @GetMapping(value = "/ics", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getIcsCalendar() {
        String url = "https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01";

        try {
            String icsContent = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // Blocks to get result (sync behavior)
            return ResponseEntity.ok(icsContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching ICS: " + e.getMessage());
        }
    }

    @GetMapping(value = "/ics/1", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<Summary> getIcsCalendarEvent1() {
        String url = "https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01";

        // try {
            String icsContent = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();  // Blocks to get result (sync behavior)

            ICalendar ical = biweekly.Biweekly.parse(icsContent).first();
            // if (ical == null) {
            //     return ResponseEntity.status(500).body("Failed to parse ICS content.");
            // }

            VEvent firstEvent = ical.getEvents().isEmpty() ? null : ical.getEvents().get(0);

            // if (firstEvent == null) {
            //     return ResponseEntity.status(404).body("No events found in ICS.");
            // }

            return ResponseEntity.ok(firstEvent.getSummary());

        // }
        // catch (Exception e) {
        //     return ResponseEntity.internalServerError()
        //             .body("Error fetching ICS: " + e.getMessage());
        // }
    }
}
