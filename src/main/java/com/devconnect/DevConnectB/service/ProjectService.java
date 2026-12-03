package com.devconnect.DevConnectB.service;

import com.devconnect.DevConnectB.model.Project;

import java.util.List;
import java.util.Map;

public interface ProjectService {

    public List<Project> getAllProjects();
    public List<Project>getProjectsCreatedByDeveloper(long developerId);
    public Project createProject(Project newProject);
    public Project replaceProject(long projectId, Project newProject);
    public Project updateProject(long projectId, Map<String,Object> updatedValues);
    public boolean deleteProject(long projectId);


}
