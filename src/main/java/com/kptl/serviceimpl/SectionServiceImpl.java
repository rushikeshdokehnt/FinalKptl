package com.kptl.serviceimpl;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.repository.SectionMasterRepository;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.SectionDropdownDto;
import com.kptl.service.SectionService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SectionServiceImpl implements SectionService {

	private final SectionMasterRepository sectionMasterRepository;

	@Override
	public ResponseEntity<ApiResponseDto> getSectionDropdown(HttpServletRequest request, Long projectId) {
		List<SectionDropdownDto> dropdown = sectionMasterRepository
				.findByProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionIdAsc(projectId)
				.stream()
				.map(section -> new SectionDropdownDto(
						section.getSectionId(),
						section.getFromAp() + "-" + section.getToAp()))
				.toList();

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Section dropdown fetched successfully")
				.data(dropdown)
				.build());
	}
}