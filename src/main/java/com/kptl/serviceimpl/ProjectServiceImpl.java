package com.kptl.serviceimpl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.ProjectMaster;
import com.kptl.entity.ProjectState;
import com.kptl.entity.ProjectUser;
import com.kptl.entity.StateMaster;
import com.kptl.entity.UserMaster;
import com.kptl.mapper.ProjectMasterMapper;
import com.kptl.repository.ProjectMasterRepository;
import com.kptl.repository.ProjectStateRepository;
import com.kptl.repository.ProjectUserRepository;
import com.kptl.repository.StateMasterRepository;
import com.kptl.repository.UserMasterRepository;
import com.kptl.request.dto.CreateProjectRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.service.ProjectService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMasterMapper projectMasterMapper;
    private final ProjectMasterRepository projectMasterRepository;
    private final StateMasterRepository stateMasterRepository;
    private final UserMasterRepository userMasterRepository;
    private final ProjectStateRepository projectStateRepository;
    private final ProjectUserRepository projectUserMappingRepository;

    @Override
    @Transactional
    public ResponseEntity<ApiResponseDto> createProject(
            HttpServletRequest request,
            CreateProjectRequestDto createProjectRequestDto) {

        // Validate project code
        if (projectMasterRepository.existsByProjectCodeIgnoreCaseAndDeletedDateIsNull(
                createProjectRequestDto.getProjectCode())) {

            throw new IllegalArgumentException(
                    "Project code already exists");
        }

        // Remove duplicate state and user IDs
        Set<Long> stateIds = new HashSet<>(
                createProjectRequestDto.getStateIds());

        Set<Long> userIds = new HashSet<>(
                createProjectRequestDto.getUserIds());

        // Fetch and validate states
        List<StateMaster> states = stateMasterRepository
                .findAllByStateIdInAndDeletedDateIsNull(stateIds);

        if (states.size() != stateIds.size()) {
            throw new IllegalArgumentException(
                    "Please select valid state ID");
        }

        // Fetch and validate users
        List<UserMaster> users = userMasterRepository
                .findAllByUserIdInAndDeletedDateIsNull(userIds);

        if (users.size() != userIds.size()) {
            throw new IllegalArgumentException(
                    "Please select valid users");
        }

        // Map request DTO to entity
        ProjectMaster projectMaster = projectMasterMapper
                .toProjectMaster(createProjectRequestDto);

        // Save project
        ProjectMaster savedProject =
                projectMasterRepository.save(projectMaster);

        // Prepare project-state mappings
        List<ProjectState> projectStates = states.stream()
                .map(state -> {

                    ProjectState projectState = new ProjectState();

                    projectState.setProjectMaster(savedProject);
                    projectState.setStateMaster(state);

                    return projectState;

                }).toList();

        projectStateRepository.saveAll(projectStates);

        // Prepare project-user mappings
        List<ProjectUser> projectUsers = users.stream()
                .map(user -> {

                    ProjectUser projectUser =
                            new ProjectUser();

                    projectUser.setProjectMaster(savedProject);
                    projectUser.setUserMaster(user);

                    return projectUser;

                }).toList();

        projectUserMappingRepository.saveAll(projectUsers);

        log.info(
                "Project created successfully. Project ID: {}, States: {}, Users: {}",
                savedProject.getProjectId(),
                projectStates.size(),
                projectUsers.size());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponseDto.builder()
                        .message("Project created successfully")
                        .data(savedProject.getProjectName())
                        .build());
    }

	@Override
	public ResponseEntity<ApiResponseDto> getProjects(HttpServletRequest request, Long projectId) {
		// TODO Auto-generated method stub
		return null;
	}
}