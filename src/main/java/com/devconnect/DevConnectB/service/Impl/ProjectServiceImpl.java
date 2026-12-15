package com.devconnect.DevConnectB.service.Impl;

import com.devconnect.DevConnectB.dto.*;
import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.model.Project;
import com.devconnect.DevConnectB.repository.DeveloperRepository;
import com.devconnect.DevConnectB.repository.ProjectRepository;
import com.devconnect.DevConnectB.service.ProjectService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.function.Consumer;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {
    private final ProjectRepository repository;
    private final DeveloperRepository developers;
    private final ObjectMapper mapper;
    public ProjectServiceImpl(ProjectRepository repository, DeveloperRepository developers, ObjectMapper mapper) { this.repository=repository; this.developers=developers; this.mapper=mapper; }
    @Transactional(readOnly=true) public List<ProjectResponse> getAllProjects() { return repository.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly=true) public ProjectResponse getProjectById(long id) { return repository.findById(id).map(this::response).orElse(null); }
    @Transactional(readOnly=true) public List<ProjectResponse> getProjectsCreatedByDeveloper(long id) { return repository.findDistinctByOwner_Id(id).stream().map(this::response).toList(); }
    @Transactional(readOnly=true) public List<ProjectResponse> getProjectsBySkills(String skill) { return repository.findByRequiredSkill(skill).stream().map(this::response).toList(); }
    public ProjectResponse createProject(ProjectRequest r) { Project p=new Project(); apply(p,r); return response(repository.save(p)); }
    public ProjectResponse replaceProject(long id, ProjectRequest r) { Project p=repository.findById(id).orElse(null); if(p==null)return null; apply(p,r); return response(repository.save(p)); }
    public ProjectResponse updateProject(long id, ProjectPatchRequest r) {
        Project p=repository.findById(id).orElse(null); if(p==null)return null;
        patch(r.title(),p::setTitle); patch(r.description(),p::setDescription);
        patchList(r.requiredSkills(),p::setRequiredSkills); patchList(r.techStack(),p::setTechStack); patchList(r.lookingFor(),p::setLookingFor);
        if(r.ownerId()!=null) {
            if(r.ownerId().isNull()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"ownerId cannot be null");
            p.setOwner(owner(r.ownerId().asLong()));
        }
        if(r.maxTeamSize()!=null) p.setMaxTeamSize(r.maxTeamSize().isNull()?0:r.maxTeamSize().asInt());
        patch(r.status(),p::setStatus); patch(r.githubUrl(),p::setGithubUrl); patch(r.projectType(),p::setProjectType);
        return response(repository.save(p));
    }
    private void apply(Project p,ProjectRequest r) {
        p.setTitle(r.title()); p.setDescription(r.description()); p.setRequiredSkills(r.requiredSkills()); p.setTechStack(r.techStack()); p.setLookingFor(r.lookingFor());
        p.setOwner(owner(r.ownerId())); p.setMaxTeamSize(r.maxTeamSize()==null?0:r.maxTeamSize()); p.setStatus(r.status()); p.setGithubUrl(r.githubUrl()); p.setProjectType(r.projectType());
    }
    private Developer owner(Long id) { if(id==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"ownerId is required"); return developers.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Developer not found")); }
    private ProjectResponse response(Project p) { return new ProjectResponse(p.getId(),p.getTitle(),p.getDescription(),List.copyOf(p.getRequiredSkills()),List.copyOf(p.getTechStack()),List.copyOf(p.getLookingFor()),p.getOwner().getId(),p.getMaxTeamSize(),p.getStatus(),p.getCreatedAt(),p.getGithubUrl(),p.getProjectType()); }
    private void patch(JsonNode n,Consumer<String> setter) { if(n!=null) setter.accept(n.isNull()?null:n.asText()); }
    private void patchList(JsonNode n,Consumer<List<String>> setter) { if(n!=null) setter.accept(n.isNull()?null:mapper.convertValue(n,mapper.getTypeFactory().constructCollectionType(List.class,String.class))); }
}
