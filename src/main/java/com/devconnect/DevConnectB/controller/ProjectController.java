package com.devconnect.DevConnectB.controller;

import com.devconnect.DevConnectB.model.Developer;
import com.devconnect.DevConnectB.model.Project;
import com.devconnect.DevConnectB.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;

    public ProjectController(ProjectService projectService){
        this.projectService = projectService;
    }

    @GetMapping
    public List<Project> getProjects(){
        return projectService.getAllProjects();
    }

    @GetMapping("/{developerId}")
    public List<Project>getProjectsCreatedByDeveloper(@PathVariable long developerId){
        return projectService.getProjectsCreatedByDeveloper(developerId);
    }

    @PostMapping
    public ResponseEntity<Project> createProject(@RequestBody Project newProject){
        Project project = projectService.createProject(newProject);

        return ResponseEntity.status(HttpStatus.CREATED).body(project);
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<Project> replaceProject(@PathVariable long projectId,@RequestBody Project newProject){
        Project project = projectService.replaceProject(projectId,newProject);

        if(project == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(project);
    }


    @PatchMapping("/{projectId}")
    public ResponseEntity<Project> updateProject(@PathVariable long projectId, @RequestBody Map<String,Object> updatedValues){
        Project project = projectService.updateProject(projectId,updatedValues);

        if(project == null){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(project);
    }

    @DeleteMapping("/{projectId}")
    public boolean deleteProject(@PathVariable long projectId){
        boolean isDeleted = projectService.deleteProject(projectId);

        return isDeleted;
    }

}
