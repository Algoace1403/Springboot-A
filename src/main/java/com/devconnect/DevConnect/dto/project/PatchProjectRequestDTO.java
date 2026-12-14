package com.devconnect.DevConnect.dto.project;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

import java.util.List;

/**
 * Body of PATCH /api/v1/projects/{id}: only the fields to change.
 * A field that is left out, or sent as null, keeps its current value.
 * techStackIds replaces the whole tech stack; [] removes every skill.
 */
public class PatchProjectRequestDTO {

    @Pattern(regexp = "(?s).*\\S.*", message = "Project title must not be blank")
    @Size(max = 255, message = "Project title must not exceed 255 characters")
    private String projectTitle;

    @Pattern(regexp = "(?s).*\\S.*", message = "Description must not be blank")
    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    private Long ownerId;

    @URL(message = "Please enter a valid URL")
    @Size(min = 1, max = 255, message = "URL must be between 1 and 255 characters")
    private String githubUrl;

    private List<@NotNull Long> techStackIds;

    public PatchProjectRequestDTO() {}

    public String getProjectTitle() {
        return projectTitle;
    }

    public void setProjectTitle(String projectTitle) {
        this.projectTitle = projectTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getGithubUrl() {
        return githubUrl;
    }

    public void setGithubUrl(String githubUrl) {
        this.githubUrl = githubUrl;
    }

    public List<Long> getTechStackIds() {
        return techStackIds;
    }

    public void setTechStackIds(List<Long> techStackIds) {
        this.techStackIds = techStackIds;
    }
}
