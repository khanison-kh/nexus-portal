package com.edt.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.edt.dto.StudentGroupDto;
import com.edt.service.StudentGroupService;

import lombok.RequiredArgsConstructor;

/**
 * REST controller for managing student groups.
 */
@RestController
@RequestMapping("/api/test/student-groups")
@RequiredArgsConstructor
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost", "http://localhost:80"})
public class StudentGroupController {

    private final StudentGroupService studentGroupService;

    /**
     * GET /api/test/student-groups : Get all student groups
     *
     * @return the ResponseEntity with status 200 (OK) and the list of student groups in body
     */
    @GetMapping
    public ResponseEntity<List<StudentGroupDto>> getAllStudentGroups() {
        List<StudentGroupDto> studentGroups = studentGroupService.getAllStudentGroups();
        return ResponseEntity.ok(studentGroups);
    }
}
