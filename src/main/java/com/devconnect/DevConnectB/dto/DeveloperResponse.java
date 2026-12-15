package com.devconnect.DevConnectB.dto;

import java.time.LocalDateTime;
import java.util.List;

public record DeveloperResponse(Long id, String firstName, String lastName, String email, String phone,
        String bio, String city, String linkedinURL, String githubURL, List<String> skills,
        String organisation, LocalDateTime createdAt) { }
