package com.edt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edt.model.entity.academics.StudentGroup;
import com.edt.model.enums.StudentGroupCode;

public interface StudentGroupRepository extends JpaRepository<StudentGroup, Long> {
    Optional<StudentGroup> findByCode(StudentGroupCode code);
}
