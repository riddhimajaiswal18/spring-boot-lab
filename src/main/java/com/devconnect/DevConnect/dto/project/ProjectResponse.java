package com.devconnect.DevConnect.dto.project;

import com.devconnect.DevConnect.dto.skill.SkillSummary;

import java.time.LocalDateTime;
import java.util.List;

public class ProjectResponse {

    private Long projectId;
    private String projectTitle;
    private String projectDescription;
    private List<String> skills;
    private List<SkillSummary> techStack;
    private OwnerSummary owner;
    private String gitHubUrl;
    private LocalDateTime projectCreatedAt;

    public ProjectResponse() {}

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getProjectDescription() {
        return projectDescription;
    }

    public void setProjectDescription(String projectDescription) {
        this.projectDescription = projectDescription;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public List<SkillSummary> getTechStack() {
        return techStack;
    }

    public void setTechStack(List<SkillSummary> techStack) {
        this.techStack = techStack;
    }

    public OwnerSummary getOwner() {
        return owner;
    }

    public void setOwner(OwnerSummary owner) {
        this.owner = owner;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }

    public LocalDateTime getProjectCreatedAt() {
        return projectCreatedAt;
    }

    public void setProjectCreatedAt(LocalDateTime projectCreatedAt) {
        this.projectCreatedAt = projectCreatedAt;
    }
}
