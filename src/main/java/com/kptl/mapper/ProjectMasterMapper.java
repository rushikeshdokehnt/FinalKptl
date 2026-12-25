package com.kptl.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.kptl.entity.ProjectMaster;
import com.kptl.request.dto.CreateProjectRequestDto;

@Mapper(componentModel = "spring")
public interface ProjectMasterMapper {
	
	@Mapping(target = "projectId", ignore = true)
    @Mapping(target = "projectStatus", constant = "PENDING")
    @Mapping(target = "actualCompletionDate", ignore = true)
	ProjectMaster toProjectMaster(CreateProjectRequestDto createProjectRequestDto);
}
