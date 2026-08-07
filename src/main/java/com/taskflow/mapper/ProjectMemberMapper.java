package com.taskflow.mapper;

import com.taskflow.dto.response.ProjectMemberResponse;
import com.taskflow.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "projectName", source = "project.name")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    ProjectMemberResponse toResponse(ProjectMember member);
}