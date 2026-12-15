package com.devconnect.DevConnectB.controller;

import com.devconnect.DevConnectB.dto.*;
import com.devconnect.DevConnectB.service.ProjectService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService service;
    public ProjectController(ProjectService service) { this.service=service; }
    @GetMapping public List<ProjectResponse> getProjects() { return service.getAllProjects(); }
    @GetMapping("/search") public List<ProjectResponse> getProjectsBySkill(@RequestParam String skill) { return service.getProjectsBySkills(skill); }
    @GetMapping("/developer/{developerId}") public List<ProjectResponse> getProjectsCreatedByDeveloper(@PathVariable long developerId) { return service.getProjectsCreatedByDeveloper(developerId); }
    @GetMapping("/{projectId}") public ResponseEntity<ProjectResponse> getProjectById(@PathVariable long projectId) { ProjectResponse p=service.getProjectById(projectId); return p==null?ResponseEntity.notFound().build():ResponseEntity.ok(p); }
    @PostMapping public ResponseEntity<ProjectResponse> createProject(@RequestBody ProjectRequest request) { return ResponseEntity.status(HttpStatus.CREATED).body(service.createProject(request)); }
    @PutMapping("/{projectId}") public ResponseEntity<ProjectResponse> replaceProject(@PathVariable long projectId,@RequestBody ProjectRequest request) { ProjectResponse p=service.replaceProject(projectId,request); return p==null?ResponseEntity.notFound().build():ResponseEntity.ok(p); }
    @PatchMapping("/{projectId}") public ResponseEntity<ProjectResponse> updateProject(@PathVariable long projectId,@RequestBody ProjectPatchRequest request) { ProjectResponse p=service.updateProject(projectId,request); return p==null?ResponseEntity.notFound().build():ResponseEntity.ok(p); }
}
