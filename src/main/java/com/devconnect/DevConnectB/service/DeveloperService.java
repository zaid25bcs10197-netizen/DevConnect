package com.devconnect.DevConnectB.service;
import com.devconnect.DevConnectB.dto.*;
import java.util.List;
public interface DeveloperService {
    List<DeveloperResponse> getAllDevelopers();
    DeveloperResponse getDeveloperById(long id);
    List<DeveloperResponse> getDeveloperBySkills(String skill);
    DeveloperResponse addDeveloper(DeveloperRequest request);
    DeveloperResponse replaceDeveloper(long id, DeveloperRequest request);
    DeveloperResponse updateDeveloper(long id, DeveloperPatchRequest request);
}
