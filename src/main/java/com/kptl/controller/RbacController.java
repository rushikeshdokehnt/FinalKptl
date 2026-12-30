package com.kptl.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.kptl.request.dto.RoleUsecasesRequestDto;
import com.kptl.request.dto.UpdateRoleUsecasesRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.RbacService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import static com.kptl.constant.ApiConstant.RBAC;
import static com.kptl.constant.ApiConstant.ADD_ROLE_USECASES;
import static com.kptl.constant.ApiConstant.ROLE_USECASES;
import static com.kptl.constant.ApiConstant.ROLE_LIST;

@RestController
@RequestMapping(RBAC)
@RequiredArgsConstructor
@Slf4j
public class RbacController {
	
	private final RbacService rbacService;

	@PostMapping(ADD_ROLE_USECASES)
	public ResponseEntity<ApiResponseDto> addRoleUsecase(HttpServletRequest request,@RequestBody RoleUsecasesRequestDto roleUsecasesRequestDto){
		log.info("RbacController: addRoleUsecase api called "+roleUsecasesRequestDto.getRoleName());
		return rbacService.addRoleUsecase(request,roleUsecasesRequestDto);
	}
	
	@GetMapping(ROLE_USECASES)
	public ResponseEntity<ApiResponseDto> getRoleUsecase(HttpServletRequest request){
		log.info("RbacController: getRoleUsecase api called");
		return rbacService.getRoleUsecase(request);
	}

	@GetMapping("/rolewise-permissions")
	public ResponseEntity<ApiResponseDto> getRolewisePermissions(@RequestParam(required = false) Long roleId){
		log.info("RbacController: getRolewisePermissions api called for roleId={}", roleId);
		return rbacService.getRolewisePermissions(roleId);
	}
	
	@GetMapping(ROLE_LIST)
	public ResponseEntity<ApiResponseDto> getRoleList(){
		log.info("RbacController: getRoleList api called");
		return rbacService.getRoleList();
	}
	
	@PutMapping(ROLE_USECASES)
	public ResponseEntity<ApiResponseDto> updateRoleUsecase(HttpServletRequest request,@RequestBody UpdateRoleUsecasesRequestDto updateRoleUsecasesRequestDto){
		log.info("RbacController: updateRoleUsecase api called for roleId " + updateRoleUsecasesRequestDto.getRoleId());
		return rbacService.updateRoleUsecase(request, updateRoleUsecasesRequestDto);
	}
	
}
