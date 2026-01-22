package com.edt.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.edt.model.entity.identity.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}
