package com.devconnect.DevConnectB.service.Impl;

import com.devconnect.DevConnectB.dto.*;
import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.repository.DeveloperRepository;
import com.devconnect.DevConnectB.service.DeveloperService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {
    private final DeveloperRepository repository;
    private final ObjectMapper mapper;
    public DeveloperServiceImpl(DeveloperRepository repository, ObjectMapper mapper) { this.repository = repository; this.mapper = mapper; }
    @Transactional(readOnly = true) public List<DeveloperResponse> getAllDevelopers() { return repository.findAll().stream().map(this::response).toList(); }
    @Transactional(readOnly = true) public DeveloperResponse getDeveloperById(long id) { return repository.findById(id).map(this::response).orElse(null); }
    @Transactional(readOnly = true) public List<DeveloperResponse> getDeveloperBySkills(String skill) { return repository.findBySkill(skill).stream().map(this::response).toList(); }
    public DeveloperResponse addDeveloper(DeveloperRequest r) {
        if (repository.existsByEmailIgnoreCase(r.email()) || (r.phone()!=null && repository.existsByPhone(r.phone()))) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone already exists");
        return response(repository.save(from(r)));
    }
    public DeveloperResponse replaceDeveloper(long id, DeveloperRequest r) {
        Developer d = repository.findById(id).orElse(null); if (d == null) return null;
        checkUnique(r.email(), r.phone(), id); apply(d, r); return response(repository.save(d));
    }
    public DeveloperResponse updateDeveloper(long id, DeveloperPatchRequest r) {
        Developer d = repository.findById(id).orElse(null); if (d == null) return null;
        patch(r.firstName(), d::setFirstName); patch(r.lastName(), d::setLastName);
        patch(r.email(), v -> { if (v != null && repository.existsByEmailIgnoreCaseAndIdNot(v, id)) conflict(); d.setEmail(v); });
        patch(r.phone(), v -> { if (v != null && repository.existsByPhoneAndIdNot(v, id)) conflict(); d.setPhone(v); });
        patch(r.bio(), d::setBio); patch(r.city(), d::setCity); patch(r.linkedinURL(), d::setLinkedinURL);
        patch(r.githubURL(), d::setGithubURL); patch(r.organisation(), d::setOrganisation);
        if (r.skills()!=null) d.setSkills(r.skills().isNull()?null:mapper.convertValue(r.skills(), mapper.getTypeFactory().constructCollectionType(List.class, String.class)));
        return response(repository.save(d));
    }
    private Developer from(DeveloperRequest r) { Developer d=new Developer(); apply(d,r); return d; }
    private void apply(Developer d, DeveloperRequest r) { d.setFirstName(r.firstName()); d.setLastName(r.lastName()); d.setEmail(r.email()); d.setPhone(r.phone()); d.setBio(r.bio()); d.setCity(r.city()); d.setLinkedinURL(r.linkedinURL()); d.setGithubURL(r.githubURL()); d.setSkills(r.skills()); d.setOrganisation(r.organisation()); }
    private DeveloperResponse response(Developer d) { return new DeveloperResponse(d.getId(),d.getFirstName(),d.getLastName(),d.getEmail(),d.getPhone(),d.getBio(),d.getCity(),d.getLinkedinURL(),d.getGithubURL(),List.copyOf(d.getSkills()),d.getOrganisation(),d.getCreatedAt()); }
    private void patch(JsonNode n, Consumer<String> setter) { if(n!=null) setter.accept(n.isNull()?null:n.asText()); }
    private void checkUnique(String email,String phone,long id) { if(repository.existsByEmailIgnoreCaseAndIdNot(email,id)||(phone!=null&&repository.existsByPhoneAndIdNot(phone,id))) conflict(); }
    private void conflict() { throw new ResponseStatusException(HttpStatus.CONFLICT,"Email or phone already exists"); }
}
