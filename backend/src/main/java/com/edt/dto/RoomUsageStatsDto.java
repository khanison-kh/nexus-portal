package com.edt.dto;

public record RoomUsageStatsDto(
    String roomType,
    int totalSlots,
    int usedSlots,
    double usagePercentage
) {
}
