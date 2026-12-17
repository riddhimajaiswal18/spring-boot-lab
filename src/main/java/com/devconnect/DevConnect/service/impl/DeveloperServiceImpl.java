package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.ReplaceDeveloperRequest;
import com.devconnect.DevConnect.dto.skill.SkillSummary;
import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;
import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;
import com.devconnect.DevConnect.service.DeveloperService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(DeveloperRepository developerRepository, SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    @Override
    public List<DeveloperResponse> getAllDevelopers() {
        List<Developer> developers = developerRepository.findAll();
        return toResponseList(developers);
    }

    @Override
    public DeveloperResponse getDeveloperById(Long id) {
        Developer developer = findDeveloper(id);
        return toResponse(developer);
    }

    @Override
    public List<DeveloperResponse> getDevelopersBySkill(String skill) {
        List<Developer> developers = developerRepository.findBySkillName(skill);
        return toResponseList(developers);
    }

    @Override
    public DeveloperResponse createDeveloper(CreateDeveloperRequest request) {
        if (request.getName() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (request.getEmail() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (request.getPhoneNumber() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
        }
        if (request.getBio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio is required");
        }

        if (developerRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        if (developerRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }

        Developer developer = new Developer();
        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        replaceSkills(developer, request.getSkillIds());

        Developer saved = developerRepository.save(developer);
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse replaceDeveloper(Long id, ReplaceDeveloperRequest request) {
        Developer developer = findDeveloper(id);

        if (request.getName() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name is required");
        }
        if (request.getEmail() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required");
        }
        if (request.getPhoneNumber() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone number is required");
        }
        if (request.getBio() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Bio is required");
        }

        if (developerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }
        if (developerRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
        }

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInUrl());
        developer.setGithubInURL(request.getGithubUrl());
        developer.setYearsOfExperience(request.getYearsOfExperience());
        replaceSkills(developer, request.getSkillIds());

        Developer saved = developerRepository.save(developer);
        developerRepository.flush();
        return toResponse(saved);
    }

    @Override
    public DeveloperResponse updateDeveloper(Long id, PatchDeveloperRequest request) {
        Developer developer = findDeveloper(id);

        if (request.getName() != null) {
            developer.setName(request.getName());
        }
        if (request.getEmail() != null) {
            if (developerRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
            }
            developer.setEmail(request.getEmail());
        }
        if (request.getPhoneNumber() != null) {
            if (developerRepository.existsByPhoneNumberAndIdNot(request.getPhoneNumber(), id)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "Phone number already exists");
            }
            developer.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }
        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }
        if (request.getLinkedInUrl() != null) {
            developer.setLinkedInURL(request.getLinkedInUrl());
        }
        if (request.getGithubUrl() != null) {
            developer.setGithubInURL(request.getGithubUrl());
        }
        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(request.getYearsOfExperience());
        }
        if (request.getSkillIds() != null) {
            replaceSkills(developer, request.getSkillIds());
        }

        Developer saved = developerRepository.save(developer);
        developerRepository.flush();
        return toResponse(saved);
    }

    private Developer findDeveloper(Long id) {
        Optional<Developer> found = developerRepository.findById(id);
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return found.get();
    }

    private void replaceSkills(Developer developer, List<Long> skillIds) {
        if (developer.getSkills() == null) {
            developer.setSkills(new ArrayList<Skill>());
        }
        developer.getSkills().clear();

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
            developer.getSkills().add(found.get());
        }
    }

    private List<DeveloperResponse> toResponseList(List<Developer> developers) {
        List<DeveloperResponse> responses = new ArrayList<DeveloperResponse>();
        for (Developer developer : developers) {
            responses.add(toResponse(developer));
        }
        return responses;
    }

    private DeveloperResponse toResponse(Developer developer) {
        DeveloperResponse response = new DeveloperResponse();
        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInUrl(developer.getLinkedInURL());
        response.setGithubUrl(developer.getGithubInURL());
        response.setYearsOfExperience(developer.getYearsOfExperience());
        response.setCreatedAt(developer.getCreatedAt());
        response.setUpdatedAt(developer.getUpdatedAt());

        List<SkillSummary> skillSummaries = new ArrayList<SkillSummary>();
        if (developer.getSkills() != null) {
            for (Skill skill : developer.getSkills()) {
                SkillSummary summary = new SkillSummary();
                summary.setId(skill.getId());
                summary.setName(skill.getName());
                summary.setCategory(skill.getCategory());
                skillSummaries.add(summary);
            }
        }
        response.setSkills(skillSummaries);
        return response;
    }
}
