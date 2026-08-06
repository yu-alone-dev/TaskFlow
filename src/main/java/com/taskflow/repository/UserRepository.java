package com.taskflow.repository;

import com.taskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // ==================== Поиск по данным Пользователя ====================
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);

    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    // ==================== Поиск по Совпадениям ====================
    List<User> findByUsernameContainingIgnoreCase(String keyword);
    List<User> findByEmailContainingIgnoreCase(String keyword);

    List<User> findByRole(User.Role role);

    // ==================== Поиск по Датам ====================
    List<User> findByCreatedAtAfter(LocalDateTime date);
    List<User> findTop10ByOrderByCreatedAtDesc();

    List<User> findByRoleAndCreatedAtAfter(User.Role role, LocalDateTime date);
}