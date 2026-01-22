package com.edt.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edt.service.IcsParserService;
import com.edt.service.IcsParserService.ParsedEvent;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
public class TestController {

    private static final String ICS_URL = "https://edt.univ-lyon1.fr/jsp/custom/modules/plannings/anonymous_cal.jsp?resources=6165&projectId=1&calType=ical&firstDate=2025-08-18&lastDate=2026-08-01";

    private final IcsParserService icsParserService;

    @GetMapping("/ics/first")
    public ResponseEntity<ParsedEvent> getFirstEvent() {
        try {
            List<ParsedEvent> events = icsParserService.parseFromUrl(ICS_URL);

            if (events.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(events.get(0));
        } catch (IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
