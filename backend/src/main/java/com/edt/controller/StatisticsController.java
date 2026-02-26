package com.edt.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.edt.dto.IndividualRoomUsageStatsDto;
import com.edt.dto.RoomUsageStatsDto;
import com.edt.service.StatisticsService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/rooms")
    public ResponseEntity<List<RoomUsageStatsDto>> getRoomUsageStats(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(statisticsService.getRoomUsageStats(startDate, endDate));
    }

    @GetMapping("/rooms/individual")
    public ResponseEntity<List<IndividualRoomUsageStatsDto>> getIndividualRoomUsageStats(
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        return ResponseEntity.ok(statisticsService.getIndividualRoomUsageStats(startDate, endDate));
    }
}
