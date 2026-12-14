package com.devconnect.DevConnect.service.Impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.DeveloperResponseDTO;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequestDTO;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequestDTO;
import com.devconnect.DevConnect.exception.DuplicateResourceException;
import com.devconnect.DevConnect.exception.ResourceNotFoundException;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillResolver skillResolver;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillResolver skillResolver) {
        this.developerRepository = developerRepository;
        this.skillResolver = skillResolver;
    }

    @Override
    public List<DeveloperResponseDTO> getAllDevelopers() {
        return toResponses(developerRepository.findAll());
    }

    @Override
    public DeveloperResponseDTO getDeveloperById(Long developerId) {
        return DeveloperResponseDTO.from(findDeveloper(developerId));
    }

    @Override
    public List<DeveloperResponseDTO> getDevelopersBySkill(String skill) {
        return toResponses(developerRepository.getDeveloperBySkill(skill));
    }

    @Override
    @Transactional
    public DeveloperResponseDTO createDeveloper(CreateDeveloperRequestDTO request) {
        String email = normalizeEmail(request.getEmail());
        if (developerRepository.existsByEmailOrPhoneNumber(email, request.getPhoneNumber())) {
            throw duplicateContact(email, request.getPhoneNumber());
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(email);
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolve(request.getSkillIds()));

        return save(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO replaceDeveloper(Long developerId, UpdateDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);
        String email = normalizeEmail(request.getEmail());
        checkEmailIsFree(email, developerId);
        checkPhoneNumberIsFree(request.getPhoneNumber(), developerId);

        developer.setName(request.getName());
        developer.setEmail(email);
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setGitHubURL(request.getGithubUrl());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        developer.setSkills(skillResolver.resolve(request.getSkillIds()));

        return saveChanges(developer);
    }

    @Override
    @Transactional
    public DeveloperResponseDTO updateDeveloper(Long developerId, PatchDeveloperRequestDTO request) {
        Developer developer = findDeveloper(developerId);

        // null means the field was not sent (or was sent as null): keep the current value
        String email = normalizeEmail(request.getEmail());
        if (email != null) {
            checkEmailIsFree(email, developerId);
        }
        if (request.getPhoneNumber() != null) {
            checkPhoneNumberIsFree(request.getPhoneNumber(), developerId);
        }

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (email != null) {
            developer.setEmail(email);
        }
        if (request.getPhoneNumber() != null) {
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getGithubUrl() != null) {
            developer.setGitHubURL(request.getGithubUrl());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            developer.setSkills(skillResolver.resolve(request.getSkillIds()));
        }

        return saveChanges(developer);
    }

    private Developer findDeveloper(Long developerId) {
        return developerRepository.findById(developerId)
                .orElseThrow(() -> new ResourceNotFoundException("Developer", "id", developerId));
    }

    private void checkEmailIsFree(String email, Long developerId) {
        if (developerRepository.existsByEmailAndDeveloperIdNot(email, developerId)) {
            throw new DuplicateResourceException("Developer", "email", email);
        }
    }

    private void checkPhoneNumberIsFree(String phoneNumber, Long developerId) {
        if (developerRepository.existsByPhoneNumberAndDeveloperIdNot(phoneNumber, developerId)) {
            throw new DuplicateResourceException("Developer", "phone number", phoneNumber);
        }
    }

    private DeveloperResponseDTO saveChanges(Developer developer) {
        // @PreUpdate does not run when only the skills (a join table) changed, so set it here
        developer.setUpdatedAt(LocalDateTime.now());
        return save(developer);
    }

    private DeveloperResponseDTO save(Developer developer) {
        try {
            return DeveloperResponseDTO.from(developerRepository.saveAndFlush(developer));
        } catch (DataIntegrityViolationException ex) {
            // Another request took the same email or phone number after our check
            throw duplicateContact(developer.getEmail(), developer.getPhoneNumber());
        }
    }

    private DuplicateResourceException duplicateContact(String email, String phoneNumber) {
        return new DuplicateResourceException("Developer", "email or phone number", email + " / " + phoneNumber);
    }

    // Emails are stored in lower case, so Asha@x.com and asha@x.com are the same developer
    private String normalizeEmail(String email) {
        return email == null ? null : email.toLowerCase(Locale.ROOT);
    }

    private List<DeveloperResponseDTO> toResponses(List<Developer> developers) {
        return developers.stream().map(DeveloperResponseDTO::from).toList();
    }
}
