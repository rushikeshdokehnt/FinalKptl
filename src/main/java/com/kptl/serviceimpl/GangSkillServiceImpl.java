package com.kptl.serviceimpl;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.ActivityMaster;
import com.kptl.entity.GangMaster;
import com.kptl.entity.GangSkill;
import com.kptl.exception.DuplicateResourceException;
import com.kptl.exception.ResourceNotFoundException;
import com.kptl.repository.ActivityMasterRepository;
import com.kptl.repository.GangMasterRepository;
import com.kptl.repository.GangSkillRepository;
import com.kptl.request.dto.AddGangSkillDto;
import com.kptl.response.dto.ActivityTypeDropdownDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.GangSkillResponseDto;
import com.kptl.service.GangSkillService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GangSkillServiceImpl implements GangSkillService {

	private final GangSkillRepository gangSkillRepository;
	private final GangMasterRepository gangMasterRepository;
	private final ActivityMasterRepository activityMasterRepository;

	@Override
	public ResponseEntity<ApiResponseDto> addSkill(AddGangSkillDto dto) {
		if (gangSkillRepository.existsByGangMasterGangIdAndActivityMasterActivityId(
				dto.getGangId(), dto.getActivityTypeId())) {
			throw new DuplicateResourceException("Skill already assigned to this gang");
		}

		GangMaster gang = gangMasterRepository.findById(dto.getGangId())
				.orElseThrow(() -> new ResourceNotFoundException("Gang not found with id: " + dto.getGangId()));

		ActivityMaster activityType = activityMasterRepository.findById(dto.getActivityTypeId())
				.orElseThrow(() -> new ResourceNotFoundException(
						"Activity type not found with id: " + dto.getActivityTypeId()));

		GangSkill skill = GangSkill.builder()
				.gangMaster(gang)
				.activityMaster(activityType)
				.proficiencyScore(dto.getProficiencyScore())
				.experienceMonths(dto.getExperienceMonths())
				.standardProductivity(dto.getStandardProductivity())
				.productivityUnit(dto.getProductivityUnit())
				.minimumManpower(dto.getMinimumManpower())
				.isPrimarySkill(dto.getIsPrimarySkill() != null ? dto.getIsPrimarySkill() : false)
				.build();

		gangSkillRepository.save(skill);

		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDto.builder()
				.success(true)
				.message("Gang skill added successfully")
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> getSkillsByGangId(Long gangId) {
		List<GangSkillResponseDto> list = gangSkillRepository.findByGangMasterGangIdAndDeletedDateIsNull(gangId)
				.stream()
				.map(s -> GangSkillResponseDto.builder()
						.gangSkillId(s.getGangSkillId())
						.gangId(s.getGangMaster().getGangId())
						.activityTypeId(s.getActivityMaster().getActivityId())
						.activityType(s.getActivityMaster().getActivityType())
						.proficiencyScore(s.getProficiencyScore())
						.experienceMonths(s.getExperienceMonths())
						.standardProductivity(s.getStandardProductivity())
						.productivityUnit(s.getProductivityUnit())
						.minimumManpower(s.getMinimumManpower())
						.isPrimarySkill(s.getIsPrimarySkill())
						.build())
				.collect(Collectors.toList());

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang skills fetched successfully")
				.data(list)
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> getActivityTypeDropdown() {
		List<ActivityTypeDropdownDto> list = activityMasterRepository.findAll()
				.stream()
				.map(a -> new ActivityTypeDropdownDto(a.getActivityId(), a.getActivityType()))
				.collect(Collectors.toList());

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Activity types fetched successfully")
				.data(list)
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> updateSkill(Long gangSkillId, AddGangSkillDto dto) {
		GangSkill skill = gangSkillRepository.findById(gangSkillId)
				.orElseThrow(() -> new ResourceNotFoundException("Gang skill not found with id: " + gangSkillId));

		if (dto.getActivityTypeId() != null) {
			ActivityMaster activityType = activityMasterRepository.findById(dto.getActivityTypeId())
					.orElseThrow(() -> new ResourceNotFoundException(
							"Activity type not found with id: " + dto.getActivityTypeId()));
			skill.setActivityMaster(activityType);
		}
		skill.setProficiencyScore(dto.getProficiencyScore());
		skill.setExperienceMonths(dto.getExperienceMonths());
		skill.setStandardProductivity(dto.getStandardProductivity());
		skill.setProductivityUnit(dto.getProductivityUnit());
		skill.setMinimumManpower(dto.getMinimumManpower());
		if (dto.getIsPrimarySkill() != null) skill.setIsPrimarySkill(dto.getIsPrimarySkill());

		gangSkillRepository.save(skill);

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang skill updated successfully")
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> deleteSkill(Long gangSkillId) {
		GangSkill skill = gangSkillRepository.findById(gangSkillId)
				.orElseThrow(() -> new ResourceNotFoundException("Gang skill not found with id: " + gangSkillId));
		skill.setDeletedDate(Instant.now());
		gangSkillRepository.save(skill);

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang skill deleted successfully")
				.build());
	}
}
