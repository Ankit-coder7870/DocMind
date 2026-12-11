package com.doc.repository;

import com.doc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUserName(String userName);
    Optional<User> findByEmail(String email);

    Boolean existsByUserName(String userName);
    Boolean existsByEmail(String email);
}
