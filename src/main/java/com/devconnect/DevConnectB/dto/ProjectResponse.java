package com.devconnect.DevConnectB.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectResponse(Long id, String title, String description, List<String> requiredSkills,
        List<String> techStack, List<String> lookingFor, Long ownerId, Integer maxTeamSize,
        String status, LocalDateTime createdAt, String githubUrl, String projectType) { }
