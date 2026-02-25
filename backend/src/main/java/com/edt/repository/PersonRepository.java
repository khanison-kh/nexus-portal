package com.edt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.edt.model.entity.identity.Person;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> {
}
