package com.edt.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

@Data
@AllArgsConstructor
public class RoomFreeSlotDto {
    private Long locationId;
    private String locationName;
    private Instant start;
    private Instant end;
}
