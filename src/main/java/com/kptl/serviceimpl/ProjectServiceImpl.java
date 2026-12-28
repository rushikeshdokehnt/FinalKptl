package com.kptl.serviceimpl;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kptl.entity.ProjectMaster;
import com.kptl.entity.ProjectState;
import com.kptl.entity.ProjectUser;
import com.kptl.entity.SectionMaster;
import com.kptl.entity.StateMaster;
import com.kptl.entity.UserMaster;
import com.kptl.enums.BlockageStatus;
import com.kptl.enums.TowerActivityStatus;
import com.kptl.enums.WorkStatus;
import com.kptl.mapper.ProjectMasterMapper;
import com.kptl.repository.ProjectMasterRepository;
import com.kptl.repository.ProjectStateRepository;
import com.kptl.repository.ProjectUserRepository;
import com.kptl.repository.SectionMasterRepository;
import com.kptl.repository.StateMasterRepository;
import com.kptl.repository.TowerActivityRepository;
import com.kptl.repository.TowerBlockageRepository;
import com.kptl.repository.TowerMasterRepository;
import com.kptl.repository.UserMasterRepository;
import com.kptl.request.dto.CreateProjectRequestDto;
import com.kptl.response.dto.ApiResponseDto;
import com.kptl.response.dto.OverviewCardsDto;
import com.kptl.response.dto.PagedResponseDto;
import com.kptl.response.dto.ProjectDropdownDto;
import com.kptl.response.dto.ProjectHealthResponseDto;
import com.kptl.response.dto.ProjectOverviewResponseDto;
import com.kptl.response.dto.ProjectSummaryResponseDto;
import com.kptl.response.dto.SectionWiseExecutionDto;
import com.kptl.service.ProjectService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import java.util.Map;
import java.util.LinkedHashMap;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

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
    private final TowerMasterRepository towerMasterRepository;
    private final TowerBlockageRepository towerBlockageRepository;
    private final SectionMasterRepository sectionMasterRepository;
    private final TowerActivityRepository towerActivityRepository;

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
    public ResponseEntity<ApiResponseDto> getProjects(
            HttpServletRequest request,
            Long projectId,
            int page,
            int size) {

        if (projectId != null) {

            ProjectMaster project = projectMasterRepository.findById(projectId)
                    .filter(p -> p.getDeletedDate() == null)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Project not found with id: " + projectId));

            return ResponseEntity.ok(ApiResponseDto.builder()
                    .success(true)
                    .message("Project fetched successfully")
                    .data(buildProjectSummary(project))
                    .build());
        }

        if (page < 0 || size <= 0 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be >= 0 and size must be between 1 and 100");
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "projectId")
        );

        Page<ProjectSummaryResponseDto> projects = projectMasterRepository
                .findByDeletedDateIsNull(pageable)
                .map(this::buildProjectSummary);

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("content", projects.getContent());
        response.put("currentPage", projects.getNumber());
        response.put("pageSize", projects.getSize());
        response.put("totalElements", projects.getTotalElements());
        response.put("totalPages", projects.getTotalPages());
        response.put("first", projects.isFirst());
        response.put("last", projects.isLast());
        response.put("hasNext", projects.hasNext());
        response.put("hasPrevious", projects.hasPrevious());

        return ResponseEntity.ok(ApiResponseDto.builder()
                .success(true)
                .message("Projects fetched successfully")
                .data(response)
                .build());
    }

	private ProjectSummaryResponseDto buildProjectSummary(ProjectMaster project) {
		Long projectId = project.getProjectId();

		String stateNames = projectStateRepository.findAll().stream()
				.filter(ps -> ps.getDeletedDate() == null
						&& ps.getProjectMaster() != null
						&& projectId.equals(ps.getProjectMaster().getProjectId())
						&& ps.getStateMaster() != null)
				.map(ps -> ps.getStateMaster().getStateName())
				.distinct()
				.collect(Collectors.joining(", "));

		long totalTowers = towerMasterRepository.countBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(projectId);
		long completedTowers = towerMasterRepository.countBySectionMaster_ProjectMaster_ProjectIdAndWorkStatusAndDeletedDateIsNull(
				projectId, WorkStatus.COMPLETED);

		double towerWork = totalTowers > 0
				? Math.round((completedTowers * 100.0 / totalTowers) * 100.0) / 100.0
				: 0.0;

		String status = computeProjectStatus(project, towerWork);

		return ProjectSummaryResponseDto.builder()
				.projectId(projectId)
				.projectName(project.getProjectName())
				.projectCode(project.getProjectCode())
				.state(stateNames)
				.totalTowers(totalTowers)
				.completedTowers(completedTowers)
				.lengthInKm(project.getLengthInKm())
				.towerWork(towerWork)
				.targetCompletionDate(project.getPlannedEndDate())
				.status(status)
				.build();
	}

	private String computeProjectStatus(ProjectMaster project, double towerWork) {
		if (towerWork >= 100.0) {
			return "On track";
		}
		Instant target = project.getPlannedEndDate();
		if (target != null && Instant.now().isAfter(target)) {
			return "Delayed";
		}
		boolean hasActiveBlockage = towerBlockageRepository
				.existsByTowerActivity_TowerMaster_SectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNullAndBlockageStatusNot(
						project.getProjectId(), BlockageStatus.RESOLVED);
		if (hasActiveBlockage) {
			return "At risk";
		}
		return "On track";
	}

	@Override
	public ResponseEntity<ApiResponseDto> getProjectHealth(HttpServletRequest request) {
		List<ProjectMaster> projects = projectMasterRepository.findAll().stream()
				.filter(p -> p.getDeletedDate() == null)
				.toList();

		long onTrack = 0;
		long atRisk = 0;
		long delayed = 0;

		for (ProjectMaster project : projects) {
			Long projectId = project.getProjectId();
			long totalTowers = towerMasterRepository.countBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(projectId);
			long completedTowers = towerMasterRepository.countBySectionMaster_ProjectMaster_ProjectIdAndWorkStatusAndDeletedDateIsNull(
					projectId, WorkStatus.COMPLETED);
			double towerWork = totalTowers > 0
					? Math.round((completedTowers * 100.0 / totalTowers) * 100.0) / 100.0
					: 0.0;

			String status = computeProjectStatus(project, towerWork);
			switch (status) {
				case "Delayed" -> delayed++;
				case "At risk" -> atRisk++;
				default -> onTrack++;
			}
		}

		ProjectHealthResponseDto health = ProjectHealthResponseDto.builder()
				.totalProjects(projects.size())
				.onTrack(onTrack)
				.atRisk(atRisk)
				.delayed(delayed)
				.build();

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Project health fetched successfully")
				.data(health)
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> getProjectOverview(HttpServletRequest request, Long projectId, int page, int size) {
		log.info("ProjectServiceImpl: fetching overview for projectId={}, page={}, size={}", projectId, page, size);

		ProjectMaster project = projectMasterRepository.findById(projectId)
				.filter(p -> p.getDeletedDate() == null)
				.orElseThrow(() -> new IllegalArgumentException("Project not found with id: " + projectId));

		long totalTowers = towerMasterRepository.countBySectionMaster_ProjectMaster_ProjectIdAndDeletedDateIsNull(projectId);
		long totalSections = sectionMasterRepository.countByProjectMaster_ProjectIdAndDeletedDateIsNull(projectId);
		long completedStringingSections = sectionMasterRepository
				.countByProjectMaster_ProjectIdAndStringingStatusAndDeletedDateIsNull(projectId, WorkStatus.COMPLETED);
		double stringingPercentage = totalSections > 0
				? Math.round((completedStringingSections * 100.0 / totalSections) * 100.0) / 100.0
				: 0.0;

		OverviewCardsDto overviewCards = OverviewCardsDto.builder()
				.totalTowers(totalTowers)
				.totalSections(totalSections)
				.lengthInKm(project.getLengthInKm())
				.stringing(stringingPercentage)
				.build();

		Page<SectionMaster> sectionPage = sectionMasterRepository
				.findByProjectMaster_ProjectIdAndDeletedDateIsNullOrderBySectionIdAsc(projectId, PageRequest.of(page, size));

		List<SectionWiseExecutionDto> sectionWiseExecution = sectionPage.getContent().stream()
				.map(section -> {
					Long sectionId = section.getSectionId();
					String range = section.getFromAp() + "-" + section.getToAp();
					long sectionTowers = towerMasterRepository.countBySectionMaster_SectionIdAndDeletedDateIsNull(sectionId);

					long surveyCount = towerActivityRepository.countCompletedBySectionAndActivityKeyword(
							sectionId, TowerActivityStatus.COMPLETED, "survey");
					long rowClearanceCount = towerActivityRepository.countCompletedBySectionAndActivityKeyword(
							sectionId, TowerActivityStatus.COMPLETED, "row");
					long foundationCount = towerActivityRepository.countCompletedBySectionAndActivityKeyword(
							sectionId, TowerActivityStatus.COMPLETED, "foundation");
					long erectionCount = towerActivityRepository.countCompletedBySectionAndActivityKeyword(
							sectionId, TowerActivityStatus.COMPLETED, "erection");
					long earthingCount = towerActivityRepository.countCompletedBySectionAndActivityKeyword(
							sectionId, TowerActivityStatus.COMPLETED, "earthing");

					return SectionWiseExecutionDto.builder()
							.sectionId(sectionId)
							.sectionName(range)
							.towerRange(range)
							.totalTowers(sectionTowers)
							.surveyCompleteCount(surveyCount)
							.rowClearanceCount(rowClearanceCount)
							.foundationCompleteCount(foundationCount)
							.erectionCompleteCount(erectionCount)
							.earthingCompleteCount(earthingCount)
							.stringingStatus(section.getStringingStatus())
							.build();
				})
				.toList();

		ProjectOverviewResponseDto response = ProjectOverviewResponseDto.builder()
				.overviewCards(overviewCards)
				.sectionWiseExecution(sectionWiseExecution)
				.build();

		log.info("ProjectServiceImpl: overview fetched for projectId={}, page={}/{}, totalSections={}, totalTowers={}",
				projectId, sectionPage.getNumber(), sectionPage.getTotalPages(), totalSections, totalTowers);

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Project overview fetched successfully")
				.data(PagedResponseDto.of(response, sectionPage))
				.build());
	}

	@Override
	public ResponseEntity<ApiResponseDto> getProjectDropdown(HttpServletRequest request) {
		List<ProjectDropdownDto> dropdown = projectMasterRepository.findAll().stream()
				.filter(p -> p.getDeletedDate() == null)
				.map(p -> ProjectDropdownDto.builder()
						.projectId(p.getProjectId())
						.projectName(p.getProjectName())
						.build())
				.toList();

		return ResponseEntity.ok(ApiResponseDto.builder()
				.success(true)
				.message("Project dropdown fetched successfully")
				.data(dropdown)
				.build());
	}
}