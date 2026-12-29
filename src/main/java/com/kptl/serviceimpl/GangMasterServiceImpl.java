package com.kptl.serviceimpl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.GangMaster;
import com.kptl.entity.VendorMaster;
import com.kptl.exception.DuplicateResourceException;
import com.kptl.exception.ResourceNotFoundException;
import com.kptl.repository.GangMasterRepository;
import com.kptl.repository.VendorMasterRepository;
import com.kptl.request.dto.AddGangDetailsDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.GangDetailsResponseDto;
import com.kptl.response.dto.PagedResponseDto;
import com.kptl.service.GangMasterService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GangMasterServiceImpl implements GangMasterService {

	private final GangMasterRepository gangMasterRepository;
	private final VendorMasterRepository vendorMasterRepository;

	@Override
	public ResponseEntity<ApiResponseDto> addGangDetails(AddGangDetailsDto dto) {
		if (gangMasterRepository.existsByGangCode(dto.getGangCode())) {
			throw new DuplicateResourceException("Gang already exists with code: " + dto.getGangCode());
		}

		VendorMaster vendor = vendorMasterRepository.findById(dto.getVendorId())
				.orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + dto.getVendorId()));

		GangMaster gang = GangMaster.builder()
				.vendorMaster(vendor)
				.gangCode(dto.getGangCode())
				.gangName(dto.getGangName())
				.gangSize(dto.getGangSize() != null ? dto.getGangSize() : 1)
				.supervisorName(dto.getSupervisorName())
				.supervisorContact(dto.getSupervisorContact())
				.gangLatitude(dto.getGangLatitude())
				.gangLongitude(dto.getGangLongitude())
				.build();

		gangMasterRepository.save(gang);

		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponseDto.builder()
				.success(true)
				.message("Gang details created successfully")
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> getGangDetails(Long vendorId, int page, int size) {
		Pageable pageable = PageRequest.of(page, size, Sort.by("gangName").ascending());
		Page<GangMaster> gangPage = (vendorId != null)
				? gangMasterRepository.findByVendorMasterVendorIdAndDeletedDateIsNull(vendorId, pageable)
				: gangMasterRepository.findByDeletedDateIsNull(pageable);

		List<GangDetailsResponseDto> content = gangPage.getContent().stream()
				.map(this::toDto)
				.collect(Collectors.toList());

		PagedResponseDto<List<GangDetailsResponseDto>> paged = PagedResponseDto.of(content, gangPage);

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang details fetched successfully")
				.data(paged)
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> getGangDetailsById(Long gangId) {
		GangMaster gang = gangMasterRepository.findById(gangId)
				.orElseThrow(() -> new ResourceNotFoundException("Gang not found with id: " + gangId));

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang details fetched successfully")
				.data(toDto(gang))
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> updateGangDetails(Long gangId, AddGangDetailsDto dto) {
		GangMaster gang = gangMasterRepository.findById(gangId)
				.orElseThrow(() -> new ResourceNotFoundException("Gang not found with id: " + gangId));

		if (dto.getVendorId() != null) {
			VendorMaster vendor = vendorMasterRepository.findById(dto.getVendorId())
					.orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + dto.getVendorId()));
			gang.setVendorMaster(vendor);
		}
		if (dto.getGangCode() != null) gang.setGangCode(dto.getGangCode());
		if (dto.getGangName() != null) gang.setGangName(dto.getGangName());
		if (dto.getGangSize() != null) gang.setGangSize(dto.getGangSize());
		gang.setSupervisorName(dto.getSupervisorName());
		gang.setSupervisorContact(dto.getSupervisorContact());
		gang.setGangLatitude(dto.getGangLatitude());
		gang.setGangLongitude(dto.getGangLongitude());

		gangMasterRepository.save(gang);

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang details updated successfully")
				.data(toDto(gang))
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> deleteGangDetails(Long gangId) {
		GangMaster gang = gangMasterRepository.findById(gangId)
				.orElseThrow(() -> new ResourceNotFoundException("Gang not found with id: " + gangId));
		gang.setDeletedDate(Instant.now());
		gangMasterRepository.save(gang);

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Gang deleted successfully")
				.build());
	}

	private GangDetailsResponseDto toDto(GangMaster gang) {
		return GangDetailsResponseDto.builder()
				.gangId(gang.getGangId())
				.vendorId(gang.getVendorMaster().getVendorId())
				.vendorName(gang.getVendorMaster().getVendorName())
				.gangCode(gang.getGangCode())
				.gangName(gang.getGangName())
				.gangSize(gang.getGangSize())
				.supervisorName(gang.getSupervisorName())
				.supervisorContact(gang.getSupervisorContact())
				.gangLatitude(gang.getGangLatitude())
				.gangLongitude(gang.getGangLongitude())
				.build();
	}
}
