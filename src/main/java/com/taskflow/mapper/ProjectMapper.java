package com.taskflow.mapper;

import com.taskflow.dto.response.ProjectResponse;
import com.taskflow.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(target = "ownerId", source = "owner.id")
    @Mapping(target = "ownerUsername", source = "owner.username")
    ProjectResponse toResponse(Project project);
}