package com.edt.dto;

public record IndividualRoomUsageStatsDto(
    Long roomId,
    String roomName,
    String roomType,
    int totalSlots,
    int usedSlots,
    double usagePercentage
) {
}
