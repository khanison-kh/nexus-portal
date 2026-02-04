package com.edt.dto;

import java.time.Instant;
import java.util.List;

public record TimetableEventDto(
    Long id,
    String icsUid,
    String summary,
    Instant startAt,
    Instant endAt,
    List<String> locations,
    List<String> teachers,
    List<String> studentGroups
) {
}
