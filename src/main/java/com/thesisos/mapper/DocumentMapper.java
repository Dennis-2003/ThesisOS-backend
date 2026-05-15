package com.thesisos.mapper;

import com.thesisos.model.dto.document.DocumentResponse;
import com.thesisos.model.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "fileSize", ignore = true)
    DocumentResponse toResponse(Document document);
}
