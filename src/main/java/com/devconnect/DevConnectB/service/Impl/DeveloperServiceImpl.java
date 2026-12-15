package com.devconnect.DevConnectB.service.Impl;

import com.devconnect.DevConnectB.dto.DeveloperPatchRequest;
import com.devconnect.DevConnectB.dto.DeveloperRequest;
import com.devconnect.DevConnectB.dto.DeveloperResponse;
import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.repository.DeveloperRepository;
import com.devconnect.DevConnectB.service.DeveloperService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository repository;

    public DeveloperServiceImpl(DeveloperRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getAllDevelopers() {
        return repository.findAll().stream().map(this::response).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DeveloperResponse getDeveloperById(long id) {
        return repository.findById(id).map(this::response).orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloperResponse> getDeveloperBySkills(String skill) {
        if (skill == null || skill.isBlank()) {
            return List.of();
        }
        return repository.findBySkill(skill.trim()).stream().map(this::response).toList();
    }

    @Override
    public DeveloperResponse addDeveloper(DeveloperRequest r) {
        String email = PatchHelper.requireNonBlank(r.email(), "email");
        if (repository.existsByEmailIgnoreCase(email) || (r.phone() != null && repository.existsByPhone(r.phone()))) {
            conflict();
        }
        Developer developer = new Developer();
        apply(developer, r, email);
        return response(repository.save(developer));
    }

    @Override
    public DeveloperResponse replaceDeveloper(long id, DeveloperRequest r) {
        Developer d = repository.findById(id).orElse(null);
        if (d == null) {
            return null;
        }
        String email = PatchHelper.requireNonBlank(r.email(), "email");
        checkUnique(email, r.phone(), id);
        apply(d, r, email);
        return response(repository.save(d));
    }

    @Override
    public DeveloperResponse updateDeveloper(long id, DeveloperPatchRequest r) {
        Developer d = repository.findById(id).orElse(null);
        if (d == null) {
            return null;
        }
        PatchHelper.applyNullableString(r.firstName(), "firstName", d::setFirstName);
        PatchHelper.applyNullableString(r.lastName(), "lastName", d::setLastName);
        PatchHelper.applyRequiredString(r.email(), "email", v -> {
            if (repository.existsByEmailIgnoreCaseAndIdNot(v, id)) {
                conflict();
            }
            d.setEmail(v);
        });
        PatchHelper.applyNullableString(r.phone(), "phone", v -> {
            if (v != null && repository.existsByPhoneAndIdNot(v, id)) {
                conflict();
            }
            d.setPhone(v);
        });
        PatchHelper.applyNullableString(r.bio(), "bio", d::setBio);
        PatchHelper.applyNullableString(r.city(), "city", d::setCity);
        PatchHelper.applyNullableString(r.linkedinURL(), "linkedinURL", d::setLinkedinURL);
        PatchHelper.applyNullableString(r.githubURL(), "githubURL", d::setGithubURL);
        PatchHelper.applyNullableString(r.organisation(), "organisation", d::setOrganisation);
        PatchHelper.applyStringList(r.skills(), "skills", d::setSkills);
        return response(repository.save(d));
    }

    private void apply(Developer d, DeveloperRequest r, String normalizedEmail) {
        d.setFirstName(r.firstName());
        d.setLastName(r.lastName());
        d.setEmail(normalizedEmail);
        d.setPhone(r.phone());
        d.setBio(r.bio());
        d.setCity(r.city());
        d.setLinkedinURL(r.linkedinURL());
        d.setGithubURL(r.githubURL());
        d.setSkills(r.skills());
        d.setOrganisation(r.organisation());
    }

    private DeveloperResponse response(Developer d) {
        return new DeveloperResponse(
                d.getId(), d.getFirstName(), d.getLastName(), d.getEmail(), d.getPhone(),
                d.getBio(), d.getCity(), d.getLinkedinURL(), d.getGithubURL(),
                List.copyOf(d.getSkills()), d.getOrganisation(), d.getCreatedAt()
        );
    }

    private void checkUnique(String email, String phone, long id) {
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)
                || (phone != null && repository.existsByPhoneAndIdNot(phone, id))) {
            conflict();
        }
    }

    private void conflict() {
        throw new ResponseStatusException(HttpStatus.CONFLICT, "Email or phone already exists");
    }
}
