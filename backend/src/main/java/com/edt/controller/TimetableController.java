package com.edt.controller;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import com.edt.dto.RoomFreeSlotDto;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.edt.dto.TimetableEventDto;
import com.edt.model.enums.StudentGroupCode;
import com.edt.service.TimetableEventService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/timetable")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class TimetableController {

    private final TimetableEventService timetableEventService;

    @GetMapping
    public ResponseEntity<List<TimetableEventDto>> getTimetableForGroupAndWeek(
        @RequestParam StudentGroupCode groupCode,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekStart
    ) {
        return ResponseEntity.ok(timetableEventService.getEventsForGroupAndWeek(groupCode, weekStart));
    }

    @GetMapping("/by-period")
    public ResponseEntity<List<TimetableEventDto>> getEventsBetweenDates(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant end,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long teacherId
    ) {
        return ResponseEntity.ok(
            timetableEventService.getEventsBetweenDates(start, end, userId, teacherId)
        );
    }

    @GetMapping("/free-slots-by-room")
        public ResponseEntity<List<RoomFreeSlotDto>> getFreeSlotsByRoom(
                @RequestParam
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate start,

                @RequestParam
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                LocalDate end,

                @RequestParam(required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
                LocalTime startTime,

                @RequestParam(required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
                LocalTime endTime
        ) {
            return ResponseEntity.ok(
                    timetableEventService.getFreeSlotsByRoom(start, end, startTime, endTime)
            );
        }
}
