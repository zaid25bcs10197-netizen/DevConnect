package com.devconnect.DevConnectB.dto;

import java.util.List;

public record DeveloperRequest(String firstName, String lastName, String email, String phone, String bio,
        String city, String linkedinURL, String githubURL, List<String> skills, String organisation) { }
