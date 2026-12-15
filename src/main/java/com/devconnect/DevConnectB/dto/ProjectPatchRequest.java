package com.devconnect.DevConnectB.dto;

import tools.jackson.databind.JsonNode;

/**
 * Partial-update payload for Project.
 * Omitted properties remain unchanged; explicit JSON null clears nullable fields
 * (title, ownerId, and maxTeamSize cannot be null).
 */
public record ProjectPatchRequest(JsonNode title, JsonNode description, JsonNode requiredSkills,
        JsonNode techStack, JsonNode lookingFor, JsonNode ownerId, JsonNode maxTeamSize,
        JsonNode status, JsonNode githubUrl, JsonNode projectType) { }
