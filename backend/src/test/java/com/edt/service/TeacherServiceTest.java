package com.edt.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.edt.dto.TeacherDto;
import com.edt.model.entity.academics.Teacher;
import com.edt.repository.TeacherRepository;

class TeacherServiceTest {

    private final TeacherRepository teacherRepository = mock(TeacherRepository.class);

    private final TeacherService service = new TeacherService(teacherRepository);

    @Test
    @DisplayName("Should return teachers sorted by display name")
    void shouldReturnTeachersSortedByDisplayName() {
        Teacher firstTeacher = new Teacher();
        firstTeacher.setId(2L);
        firstTeacher.setFirstName("Zoe");
        firstTeacher.setLastName("Martin");

        Teacher secondTeacher = new Teacher();
        secondTeacher.setId(1L);
        secondTeacher.setFirstName("Alice");
        secondTeacher.setLastName("Dupont");

        when(teacherRepository.findAll()).thenReturn(List.of(firstTeacher, secondTeacher));

        List<TeacherDto> teachers = service.getAllTeachers();

        assertEquals(2, teachers.size());
        assertEquals("Alice Dupont", teachers.get(0).displayName());
        assertEquals("Zoe Martin", teachers.get(1).displayName());
    }
}
