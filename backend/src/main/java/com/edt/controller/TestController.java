package com.edt.controller;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/test")
public class TestController {

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping(value = "/ics", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> getIcsCalendar() {
        String url = "https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01";

        try {
            String icsContent = restTemplate.getForObject(url, String.class);
            return ResponseEntity.ok(icsContent);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching ICS: " + e.getMessage());
        }
    }
}
