package com.devconnect.DevConnectB.dto;

import tools.jackson.databind.JsonNode;

/**
 * Partial-update payload for Developer.
 * Omitted properties remain unchanged; explicit JSON null clears nullable fields (email cannot be null).
 */
public record DeveloperPatchRequest(JsonNode firstName, JsonNode lastName, JsonNode email, JsonNode phone,
        JsonNode bio, JsonNode city, JsonNode linkedinURL, JsonNode githubURL, JsonNode skills,
        JsonNode organisation) { }
