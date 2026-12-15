package com.devconnect.DevConnectB.dto;

import com.fasterxml.jackson.databind.JsonNode;

/** Omitted properties are unchanged; explicit JSON null clears nullable properties. */
public record ProjectPatchRequest(JsonNode title, JsonNode description, JsonNode requiredSkills,
        JsonNode techStack, JsonNode lookingFor, JsonNode ownerId, JsonNode maxTeamSize,
        JsonNode status, JsonNode githubUrl, JsonNode projectType) { }
