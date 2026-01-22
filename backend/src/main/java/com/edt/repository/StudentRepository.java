package com.edt.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edt.model.entity.academics.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {
}
