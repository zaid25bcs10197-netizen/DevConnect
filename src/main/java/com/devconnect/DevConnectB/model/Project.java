package com.devconnect.DevConnectB.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projects")
public class Project {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    @Column(length = 4000)
    private String description;
    @ElementCollection @CollectionTable(name = "project_required_skills", joinColumns = @JoinColumn(name = "project_id")) @Column(name = "skill")
    private List<String> requiredSkills = new ArrayList<>();
    @ElementCollection @CollectionTable(name = "project_tech_stack", joinColumns = @JoinColumn(name = "project_id")) @Column(name = "technology")
    private List<String> techStack = new ArrayList<>();
    @ElementCollection @CollectionTable(name = "project_looking_for", joinColumns = @JoinColumn(name = "project_id")) @Column(name = "role")
    private List<String> lookingFor = new ArrayList<>();
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Developer owner;
    private int maxTeamSize;
    private String status;
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    private String githubUrl;
    private String projectType;

    @PrePersist void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); }
    public Long getId() { return id; }
    public void setId(Long v) { id = v; }
    public String getTitle() { return title; }
    public void setTitle(String v) { title = v; }
    public String getDescription() { return description; }
    public void setDescription(String v) { description = v; }
    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> v) { requiredSkills = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public List<String> getTechStack() { return techStack; }
    public void setTechStack(List<String> v) { techStack = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public List<String> getLookingFor() { return lookingFor; }
    public void setLookingFor(List<String> v) { lookingFor = v == null ? new ArrayList<>() : new ArrayList<>(v); }
    public Developer getOwner() { return owner; }
    public void setOwner(Developer v) { owner = v; }
    public int getMaxTeamSize() { return maxTeamSize; }
    public void setMaxTeamSize(int v) { maxTeamSize = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
    public String getGithubUrl() { return githubUrl; }
    public void setGithubUrl(String v) { githubUrl = v; }
    public String getProjectType() { return projectType; }
    public void setProjectType(String v) { projectType = v; }
}
