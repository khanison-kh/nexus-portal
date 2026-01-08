package com.edt.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edt.model.entity.academics.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {
}
