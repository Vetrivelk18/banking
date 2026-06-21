package org.example.banking.repository;

import org.example.banking.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface Useraccount extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);
}