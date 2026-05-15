package com.thesisos.mapper;

import com.thesisos.model.dto.citation.CitationResponse;
import com.thesisos.model.entity.Citation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CitationMapper {

    @Mapping(target = "documentId", source = "document.id")
    CitationResponse toResponse(Citation citation);
}
