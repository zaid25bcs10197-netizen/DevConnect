package com.devconnect.DevConnectB.service.Impl;

import com.devconnect.DevConnectB.model.Project;
import com.devconnect.DevConnectB.service.ProjectService;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProjectServiceImpl implements ProjectService {
    private final Map<Long, Project> projectStore = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    @Override
    public List<Project> getAllProjects() {
        return new ArrayList<>(projectStore.values());
    }

    @Override
    public List<Project> getProjectsCreatedByDeveloper(long developerId) {
        List<Project>projectList = new ArrayList<>();
        for(Project project : projectStore.values()){
            if(project.getOwnerId() == developerId){
                projectList.add(project);
            }
        }
        return projectList;
    }

    @Override
    public Project createProject(Project newProject) {
         newProject.setId(idCounter.getAndIncrement());
         projectStore.put(newProject.getId(),newProject);
         return newProject;
    }

    @Override
    public Project replaceProject(long projectId, Project newProject) {
        if(!projectStore.containsKey(projectId)){
            return null;
        }
        projectStore.remove(projectId);
        newProject.setId(projectId);
        projectStore.put(projectId,newProject);

        return newProject;
    }


    @Override
    public Project updateProject(long projectId, Map<String, Object> updatedValues) {

        Project existingProject = projectStore.get(projectId);

        if (existingProject == null) {
            return null;
        }

        for (Map.Entry<String, Object> entry : updatedValues.entrySet()) {

            String key = entry.getKey();
            Object value = entry.getValue();

            switch (key) {

                case "title":
                    existingProject.setTitle((String) value);
                    break;

                case "description":
                    existingProject.setDescription((String) value);
                    break;

                case "requiredSkills":
                    existingProject.setRequiredSkills((List<String>) value);
                    break;

                case "techStack":
                    existingProject.setTechStack((List<String>) value);
                    break;

                case "lookingFor":
                    existingProject.setLookingFor((List<String>) value);
                    break;

                case "maxTeamSize":
                    existingProject.setMaxTeamSize(((Number) value).intValue());
                    break;

                case "status":
                    existingProject.setStatus((String) value);
                    break;

                case "githubUrl":
                    existingProject.setGithubUrl((String) value);
                    break;

                case "projectType":
                    existingProject.setProjectType((String) value);
                    break;

                default:
                    throw new IllegalArgumentException("Invalid field: " + key);
            }
        }

        return existingProject;
    }


    @Override
    public boolean deleteProject(long projectId) {

        if(!projectStore.containsKey(projectId)){
            return false;
        }
        projectStore.remove(projectId);
        return true;
    }
}
