package com.devconnect.DevConnect.dto.developer;

import com.devconnect.DevConnect.model.Developer;

/**
 * Short form of a developer, used inside other responses.
 */
public class DeveloperSummaryDTO {

    private Long id;

    private String name;

    public DeveloperSummaryDTO() {}

    public static DeveloperSummaryDTO from(Developer developer) {
        DeveloperSummaryDTO summary = new DeveloperSummaryDTO();
        summary.id = developer.getDeveloperId();
        summary.name = developer.getName();
        return summary;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
