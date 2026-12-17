package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.OwnerSummary;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;
import com.devconnect.DevConnect.dto.project.ReplaceProjectRequest;
import com.devconnect.DevConnect.dto.skill.SkillSummary;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              DeveloperRepository developerRepository,
                              SkillRepository skillRepository) {
        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<ProjectResponse> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        return toResponseList(projects);
    }

    @Override
    public ProjectResponse getProjectById(Long projectId) {
        Project project = findProject(projectId);
        return toResponse(project);
    }

    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {
        List<Project> projects = projectRepository.findBySkillName(skill);
        return toResponseList(projects);
    }

    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {
        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        List<Project> projects = projectRepository.findByProjectOwner_Id(developerId);
        return toResponseList(projects);
    }

    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {
        if (request.getProjectTitle() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project title is required");
        }
        if (request.getProjectDescription() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project description is required");
        }

        Developer owner = findOwner(request.getOwnerId());

        Project project = new Project();
        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(owner);
        replaceSkillLabels(project, request.getSkills());
        replaceTechStack(project, request.getTechStackSkillIds());

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse replaceProject(Long projectId, ReplaceProjectRequest request) {
        Project project = findProject(projectId);

        if (request.getProjectTitle() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project title is required");
        }
        if (request.getProjectDescription() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Project description is required");
        }

        Developer owner = findOwner(request.getOwnerId());

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setGitHubUrl(request.getGitHubUrl());
        project.setProjectOwner(owner);
        replaceSkillLabels(project, request.getSkills());
        replaceTechStack(project, request.getTechStackSkillIds());

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    @Override
    public ProjectResponse updateProject(Long projectId, PatchProjectRequest request) {
        Project project = findProject(projectId);

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }
        if (request.getProjectDescription() != null) {
            project.setProjectDescription(request.getProjectDescription());
        }
        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }
        if (request.getOwnerId() != null) {
            Developer owner = findOwner(request.getOwnerId());
            project.setProjectOwner(owner);
        }
        if (request.getSkills() != null) {
            replaceSkillLabels(project, request.getSkills());
        }
        if (request.getTechStackSkillIds() != null) {
            replaceTechStack(project, request.getTechStackSkillIds());
        }

        Project saved = projectRepository.save(project);
        return toResponse(saved);
    }

    private Project findProject(Long projectId) {
        Optional<Project> found = projectRepository.findById(projectId);
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found");
        }
        return found.get();
    }

    private Developer findOwner(Long ownerId) {
        if (ownerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner id is required");
        }
        Optional<Developer> found = developerRepository.findById(ownerId);
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return found.get();
    }

    private void replaceSkillLabels(Project project, List<String> skills) {
        if (project.getSkills() == null) {
            project.setSkills(new ArrayList<String>());
        }
        project.getSkills().clear();

        if (skills == null) {
            return;
        }

        for (String skill : skills) {
            project.getSkills().add(skill);
        }
    }

    private void replaceTechStack(Project project, List<Long> skillIds) {
        if (project.getTechStack() == null) {
            project.setTechStack(new ArrayList<Skill>());
        }
        project.getTechStack().clear();

        if (skillIds == null) {
            return;
        }

        for (Long skillId : skillIds) {
            if (skillId == null) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found");
            }
            Optional<Skill> found = skillRepository.findById(skillId);
            if (found.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found");
            }
            project.getTechStack().add(found.get());
        }
    }

    private List<ProjectResponse> toResponseList(List<Project> projects) {
        List<ProjectResponse> responses = new ArrayList<ProjectResponse>();
        for (Project project : projects) {
            responses.add(toResponse(project));
        }
        return responses;
    }

    private ProjectResponse toResponse(Project project) {
        ProjectResponse response = new ProjectResponse();
        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(project.getProjectDescription());
        response.setGitHubUrl(project.getGitHubUrl());
        response.setProjectCreatedAt(project.getProjectCreatedAt());

        List<String> skillLabels = new ArrayList<String>();
        if (project.getSkills() != null) {
            for (String skill : project.getSkills()) {
                skillLabels.add(skill);
            }
        }
        response.setSkills(skillLabels);

        List<SkillSummary> techStack = new ArrayList<SkillSummary>();
        if (project.getTechStack() != null) {
            for (Skill skill : project.getTechStack()) {
                SkillSummary summary = new SkillSummary();
                summary.setId(skill.getId());
                summary.setName(skill.getName());
                summary.setCategory(skill.getCategory());
                techStack.add(summary);
            }
        }
        response.setTechStack(techStack);

        OwnerSummary ownerSummary = new OwnerSummary();
        Developer owner = project.getProjectOwner();
        if (owner != null) {
            ownerSummary.setId(owner.getId());
            ownerSummary.setName(owner.getName());
        }
        response.setOwner(ownerSummary);
        return response;
    }
}
