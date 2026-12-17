package com.devconnect.DevConnect.dto.project;

import java.util.List;

/**
 * Leave a field out, or send null, and the stored value stays as it is.
 * Only a non-null value changes that field.
 * An empty skills list or an empty techStackSkillIds list removes those skills.
 */
public class PatchProjectRequest {

    private String projectTitle;
    private String projectDescription;
    private List<String> skills;
    private List<Long> techStackSkillIds;
    private Long ownerId;
    private String gitHubUrl;

    public PatchProjectRequest() {}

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

    public List<Long> getTechStackSkillIds() {
        return techStackSkillIds;
    }

    public void setTechStackSkillIds(List<Long> techStackSkillIds) {
        this.techStackSkillIds = techStackSkillIds;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGitHubUrl() {
        return gitHubUrl;
    }

    public void setGitHubUrl(String gitHubUrl) {
        this.gitHubUrl = gitHubUrl;
    }
}
