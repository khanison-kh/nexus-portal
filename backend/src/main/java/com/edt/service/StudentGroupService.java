package com.edt.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.edt.dto.StudentGroupDto;
import com.edt.model.entity.academics.StudentGroup;
import com.edt.repository.StudentGroupRepository;

import lombok.RequiredArgsConstructor;

/**
 * Service for managing student groups.
 */
@Service
@RequiredArgsConstructor
public class StudentGroupService {

    private final StudentGroupRepository studentGroupRepository;

    /**
     * Retrieves all student groups from the database.
     *
     * @return List of StudentGroupDto objects
     */
    public List<StudentGroupDto> getAllStudentGroups() {
        return studentGroupRepository.findAll()
            .stream()
            .map(this::toDto)
            .toList();
    }

    /**
     * Converts a StudentGroup entity to a StudentGroupDto.
     *
     * @param studentGroup the entity to convert
     * @return the DTO
     */
    private StudentGroupDto toDto(StudentGroup studentGroup) {
        return new StudentGroupDto(
            studentGroup.getId(),
            studentGroup.getCode(),
            studentGroup.getAdeResourceId()
        );
    }
}
