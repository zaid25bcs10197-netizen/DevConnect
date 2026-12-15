package com.devconnect.DevConnectB.dto;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;

/** Omitted properties are unchanged; explicit JSON null clears nullable properties. */
public record DeveloperPatchRequest(JsonNode firstName, JsonNode lastName, JsonNode email, JsonNode phone,
        JsonNode bio, JsonNode city, JsonNode linkedinURL, JsonNode githubURL, JsonNode skills,
        JsonNode organisation) { }
