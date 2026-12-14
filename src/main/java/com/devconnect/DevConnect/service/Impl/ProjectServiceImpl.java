package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.PatchProjectRequestDTO;
import com.devconnect.DevConnect.dto.project.ProjectResponseDTO;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillResolver skillResolver) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<ProjectResponseDTO> getAllProjects() {
        return toResponses(projectRepository.findAll());
    }

    @Override
    public ProjectResponseDTO getProjectById(Long id) {
        return ProjectResponseDTO.from(findProject(id));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsBySkill(String skill) {
        return toResponses(projectRepository.findBySkill(skill));
    }

    @Override
    public List<ProjectResponseDTO> getProjectsByDeveloperId(Long developerId) {
        // An unknown developer is a 404; a developer without projects is an empty list
        if (!developerRepository.existsById(developerId)) {
            throw new ResourceNotFoundException("Developer", "id", developerId);
        }
        return toResponses(projectRepository.findByDeveloperId(developerId));
    }

    @Override
    @Transactional
    public ProjectResponseDTO createProject(CreateProjectRequestDTO request) {
        Developer owner = findOwner(request.getOwnerId());
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCase(
                owner.getDeveloperId(), request.getProjectTitle())) {
            throw duplicateTitle(request.getProjectTitle());
        }

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getTechStackIds()));

        return save(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO replaceProject(Long id, UpdateProjectRequestDTO request) {
        Project project = findProject(id);
        Developer owner = findOwner(request.getOwnerId());
        checkTitleIsFree(owner, request.getProjectTitle(), id);

        project.setProjectTitle(request.getProjectTitle());
        project.setDescription(request.getDescription());
        project.setOwner(owner);
        project.setGithubUrl(request.getGithubUrl());
        project.setTechStack(skillResolver.resolve(request.getTechStackIds()));

        return save(project);
    }

    @Override
    @Transactional
    public ProjectResponseDTO updateProject(Long id, PatchProjectRequestDTO request) {
        Project project = findProject(id);

        // null means the field was not sent (or was sent as null): keep the current value
        Developer owner = request.getOwnerId() != null
                ? findOwner(request.getOwnerId()) : project.getOwner();
        String title = request.getProjectTitle() != null
                ? request.getProjectTitle() : project.getProjectTitle();
        checkTitleIsFree(owner, title, id);

        project.setOwner(owner);
        project.setProjectTitle(title);
        if (request.getDescription() != null) {
            project.setDescription(request.getDescription());
        }
        if (request.getGithubUrl() != null) {
            project.setGithubUrl(request.getGithubUrl());
        }
        if (request.getTechStackIds() != null) {
            project.setTechStack(skillResolver.resolve(request.getTechStackIds()));
        }

        return save(project);
    }

    private ProjectResponseDTO save(Project project) {
        try {
            return ProjectResponseDTO.from(projectRepository.saveAndFlush(project));
        } catch (DataIntegrityViolationException ex) {
            // Another request used the same title after our check (unique index in data.sql)
            throw duplicateTitle(project.getProjectTitle());
        }
    }

    private Project findProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", "id", id));
    }

    private Developer findOwner(Long ownerId) {
        return developerRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", ownerId));
    }

    private void checkTitleIsFree(Developer owner, String title, Long projectId) {
        if (projectRepository.existsByOwnerDeveloperIdAndProjectTitleIgnoreCaseAndProjectIdNot(
                owner.getDeveloperId(), title, projectId)) {
            throw duplicateTitle(title);
        }
    }

    private DuplicateResourceException duplicateTitle(String title) {
        return new DuplicateResourceException("Project of this owner", "title", title);
    }

    private List<ProjectResponseDTO> toResponses(List<Project> projects) {
        return projects.stream().map(ProjectResponseDTO::from).toList();
    }
}
