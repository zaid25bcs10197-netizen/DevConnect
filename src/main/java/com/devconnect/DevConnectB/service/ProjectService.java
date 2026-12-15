package com.devconnect.DevConnectB.service;
import com.devconnect.DevConnectB.dto.*;
import java.util.List;
public interface ProjectService {
    List<ProjectResponse> getAllProjects();
    ProjectResponse getProjectById(long id);
    List<ProjectResponse> getProjectsCreatedByDeveloper(long developerId);
    List<ProjectResponse> getProjectsBySkills(String skill);
    ProjectResponse createProject(ProjectRequest request);
    ProjectResponse replaceProject(long id, ProjectRequest request);
    ProjectResponse updateProject(long id, ProjectPatchRequest request);
}
