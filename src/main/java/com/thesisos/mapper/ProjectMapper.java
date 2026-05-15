package com.thesisos.mapper;

import com.thesisos.model.dto.project.ProjectResponse;
import com.thesisos.model.entity.Project;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    @Mapping(target = "documentCount", expression = "java(project.getDocuments().size())")
    @Mapping(target = "citationCount", expression = "java(project.getCitations().size())")
    ProjectResponse toResponse(Project project);
}
