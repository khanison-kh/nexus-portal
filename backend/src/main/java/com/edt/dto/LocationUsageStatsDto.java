package com.edt.dto;

public record LocationUsageStatsDto(
    String roomType,
    int totalSlots,
    int usedSlots,
    double usagePercentage
) {
}
