package com.edt.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.edt.model.entity.academics.Teacher;

public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    List<Teacher> findByLastNameIgnoreCase(String lastName);

    /**
     * Cherche un enseignant dont le lastName correspond au nom complet ICS ("NOM PRENOM").
     * On trim() la valeur en DB car les exports ont parfois un espace de fin.
     */
    @Query("SELECT t FROM Teacher t WHERE TRIM(LOWER(CONCAT(t.lastName, ' ', COALESCE(t.firstName, '')))) = LOWER(TRIM(:fullName)) " +
           "OR TRIM(LOWER(t.lastName)) = LOWER(TRIM(:fullName))")
    Optional<Teacher> findByFullName(@Param("fullName") String fullName);
}
