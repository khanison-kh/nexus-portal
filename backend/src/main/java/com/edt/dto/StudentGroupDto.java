package com.edt.dto;

import com.edt.model.enums.StudentGroupCode;

/**
 * DTO for transferring student group information to the frontend.
 */
public record StudentGroupDto(
    Long id,
    StudentGroupCode code,
    Integer adeResourceId
) {
}
