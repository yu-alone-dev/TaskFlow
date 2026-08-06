package com.taskflow.repository;

import com.taskflow.entity.Project;
import com.taskflow.entity.ProjectMember;
import com.taskflow.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ProjectMemberRepository extends JpaRepository<ProjectMember, ProjectMember.ProjectMemberId>  {

    // ==================== Поиск по Проекту ====================
    List<ProjectMember> findByProject(Project project);
    List<ProjectMember> findByProjectId(Long projectId);

    // ==================== Поиск по Пользователю ====================
    List<ProjectMember> findByUser(User user);
    List<ProjectMember> findByUserId(Long userId);

    // ==================== Поиск по Датам ====================
    List<ProjectMember> findByJoinedAtAfter(LocalDateTime date);
    List<ProjectMember> findTop10ByOrderByJoinedAtDesc();
}
