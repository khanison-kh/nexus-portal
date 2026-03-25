package com.edt.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.edt.dto.TeacherDto;
import com.edt.model.entity.academics.Teacher;
import com.edt.repository.TeacherRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;

    public List<TeacherDto> getAllTeachers() {
        return teacherRepository.findAll()
            .stream()
            .map(this::toDto)
            .sorted(Comparator.comparing(TeacherDto::displayName, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    private TeacherDto toDto(Teacher teacher) {
        String firstName = teacher.getFirstName() != null ? teacher.getFirstName().trim() : "";
        String lastName = teacher.getLastName() != null ? teacher.getLastName().trim() : "";
        String displayName = (firstName + " " + lastName).trim();

        if (displayName.isBlank()) {
            displayName = "Enseignant " + teacher.getId();
        }

        return new TeacherDto(
            teacher.getId(),
            firstName,
            lastName,
            displayName
        );
    }
}
