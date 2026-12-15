package com.devconnect.DevConnectB.service.Impl;

import com.devconnect.DevConnectB.dto.ProjectPatchRequest;
import com.devconnect.DevConnectB.dto.ProjectRequest;
import com.devconnect.DevConnectB.dto.ProjectResponse;
import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.model.Project;
import com.devconnect.DevConnectB.repository.DeveloperRepository;
import com.devconnect.DevConnectB.repository.ProjectRepository;
import com.devconnect.DevConnectB.service.ProjectService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository repository;
    private final DeveloperRepository developers;

    public ProjectServiceImpl(ProjectRepository repository, DeveloperRepository developers) {
        this.repository = repository;
        this.developers = developers;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getAllProjects() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProjectById(long id) {
        return repository.findById(id).map(this::response).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsCreatedByDeveloper(long id) {
        if (!developers.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found");
        }
        return repository.findDistinctByOwner_Id(id).stream().map(this::response).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjectsBySkills(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return repository.findByRequiredSkill(skill.trim()).stream().map(this::response).toList();
    }

    @Override
    public ProjectResponse createProject(ProjectRequest r) {
        String title = PatchHelper.requireNonBlank(r.title(), "title");
        validateTeamSize(r.maxTeamSize());
        Project p = new Project();
        apply(p, r, title);
        return response(repository.save(p));
    }

    @Override
    public ProjectResponse replaceProject(long id, ProjectRequest r) {
        Project p = repository.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        String title = PatchHelper.requireNonBlank(r.title(), "title");
        validateTeamSize(r.maxTeamSize());
        apply(p, r, title);
        return response(repository.save(p));
    }

    @Override
    public ProjectResponse updateProject(long id, ProjectPatchRequest r) {
        Project p = repository.findById(id).orElse(null);
        if (p == null) {
            return null;
        }
        PatchHelper.applyRequiredString(r.title(), "title", p::setTitle);
        PatchHelper.applyNullableString(r.description(), "description", p::setDescription);
        PatchHelper.applyStringList(r.requiredSkills(), "requiredSkills", p::setRequiredSkills);
        PatchHelper.applyStringList(r.techStack(), "techStack", p::setTechStack);
        PatchHelper.applyStringList(r.lookingFor(), "lookingFor", p::setLookingFor);
        if (r.ownerId() != null) {
            if (r.ownerId().isNull() || !r.ownerId().canConvertToLong()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId must be a valid integer");
            }
            p.setOwner(owner(r.ownerId().asLong()));
        }
        if (r.maxTeamSize() != null) {
            if (r.maxTeamSize().isNull() || !r.maxTeamSize().canConvertToInt()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "maxTeamSize must be a valid integer");
            }
            int size = r.maxTeamSize().asInt();
            validateTeamSize(size);
            p.setMaxTeamSize(size);
        }
        PatchHelper.applyNullableString(r.status(), "status", p::setStatus);
        PatchHelper.applyNullableString(r.githubUrl(), "githubUrl", p::setGithubUrl);
        PatchHelper.applyNullableString(r.projectType(), "projectType", p::setProjectType);
        return response(repository.save(p));
    }

    private void apply(Project p, ProjectRequest r, String normalizedTitle) {
        p.setTitle(normalizedTitle);
        p.setDescription(r.description());
        p.setRequiredSkills(r.requiredSkills());
        p.setTechStack(r.techStack());
        p.setLookingFor(r.lookingFor());
        p.setOwner(owner(r.ownerId()));
        p.setMaxTeamSize(r.maxTeamSize() == null ? 0 : r.maxTeamSize());
        p.setStatus(r.status());
        p.setGithubUrl(r.githubUrl());
        p.setProjectType(r.projectType());
    }

    private void validateTeamSize(Integer maxTeamSize) {
        if (maxTeamSize != null && maxTeamSize < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "maxTeamSize cannot be negative");
        }
    }

    private Developer owner(Long id) {
        if (id == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ownerId is required");
        }
        return developers.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Developer not found"));
    }

    private ProjectResponse response(Project p) {
        return new ProjectResponse(
                p.getId(), p.getTitle(), p.getDescription(),
                List.copyOf(p.getRequiredSkills()), List.copyOf(p.getTechStack()),
                List.copyOf(p.getLookingFor()), p.getOwner().getId(), p.getMaxTeamSize(),
                p.getStatus(), p.getCreatedAt(), p.getGithubUrl(), p.getProjectType()
        );
    }
}
