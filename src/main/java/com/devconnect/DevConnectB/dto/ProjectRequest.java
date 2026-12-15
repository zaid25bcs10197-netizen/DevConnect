package com.devconnect.DevConnectB.dto;

import java.util.List;

public record ProjectRequest(String title, String description, List<String> requiredSkills,
        List<String> techStack, List<String> lookingFor, Long ownerId, Integer maxTeamSize,
        String status, String githubUrl, String projectType) { }
