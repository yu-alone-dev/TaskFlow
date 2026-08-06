package com.taskflow.repository;

import com.taskflow.entity.Project;
import com.taskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    // ==================== Поиск по Названию ====================
    Optional<Project> findByName(String name);
    boolean existsByName(String name);

    // ==================== Поиск по Совпадениям ====================
    List<Project> findByNameContainingIgnoreCase(String keyword);
    List<Project> findByDescriptionContainingIgnoreCase(String keyword);

    // ==================== Поиск по Владельцу ====================
    List<Project> findByOwner(User owner);
    List<Project> findByOwnerId(Long ownerId);

    // ==================== Поиск по Датам ====================
    List<Project> findByCreatedAtAfter(LocalDateTime date);
    List<Project> findTop10ByOrderByCreatedAtDesc();

    List<Project> findByUpdatedAtAfter(LocalDateTime date);
    List<Project> findTop10ByOrderByUpdatedAtDesc();
}