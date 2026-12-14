package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.SkillRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Turns the skill IDs of a request into Skill entities.
 * Shared by the developer and project services.
 */
@Component
public class SkillResolver {

    private final SkillRepository skillRepository;

    public SkillResolver(SkillRepository skillRepository) {
        this.skillRepository = skillRepository;
    }

    /**
     * Repeated IDs are ignored. Throws ResourceNotFoundException if any ID is unknown.
     */
    public List<Skill> resolve(List<Long> skillIds) {
        if (skillIds == null) {
            return List.of();
        }

        Set<Long> missingIds = new LinkedHashSet<>(skillIds);
        List<Skill> skills = skillRepository.findAllById(missingIds);
        skills.forEach(skill -> missingIds.remove(skill.getId()));

        if (!missingIds.isEmpty()) {
            throw new ResourceNotFoundException("Skill", "id", missingIds);
        }
        return skills;
    }
}
