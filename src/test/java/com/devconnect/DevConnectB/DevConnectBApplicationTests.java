package com.devconnect.DevConnectB;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:devconnect_test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class DevConnectBApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void developerAndProjectEndToEndFlow() throws Exception {
        String devPayload = """
                {
                  "firstName": "Ada",
                  "lastName": "Lovelace",
                  "email": "ada.test@example.com",
                  "phone": "9000000001",
                  "bio": "Analytical pioneer",
                  "city": "London",
                  "linkedinURL": "https://linkedin.com/in/ada",
                  "githubURL": "https://github.com/ada",
                  "skills": ["Java", "Spring Boot"],
                  "organisation": "Babbage Lab"
                }
                """;

        MvcResult createDevResult = mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(devPayload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email", is("ada.test@example.com")))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();

        long devId = objectMapper.readTree(createDevResult.getResponse().getContentAsString()).get("id").asLong();

        // Duplicate email -> 409 Conflict
        mockMvc.perform(post("/api/v1/developers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Clone",
                                  "email": "ADA.TEST@example.com",
                                  "phone": "9000000099"
                                }
                                """))
                .andExpect(status().isConflict());

        // List, get by ID, unknown ID
        mockMvc.perform(get("/api/v1/developers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/developers/{id}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName", is("Ada")));

        mockMvc.perform(get("/api/v1/developers/9999"))
                .andExpect(status().isNotFound());

        // Skill search (matching & non-matching)
        mockMvc.perform(get("/api/v1/developers/search").param("skill", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/developers/search").param("skill", "rust"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Full update (PUT)
        mockMvc.perform(put("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Ada",
                                  "lastName": "Byron",
                                  "email": "ada.test@example.com",
                                  "phone": "9000000001",
                                  "bio": "Updated bio",
                                  "city": "Bristol",
                                  "linkedinURL": "https://linkedin.com/in/ada",
                                  "githubURL": "https://github.com/ada",
                                  "skills": ["Java", "JPA"],
                                  "organisation": "Org2"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName", is("Byron")))
                .andExpect(jsonPath("$.city", is("Bristol")));

        // Partial update (PATCH): omitted fields stay unchanged, explicit null clears nullable field
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "city": "Manchester",
                                  "bio": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city", is("Manchester")))
                .andExpect(jsonPath("$.bio").value(nullValue()))
                .andExpect(jsonPath("$.lastName", is("Byron")))
                .andExpect(jsonPath("$.skills", hasSize(2)));

        // Null email on PATCH -> 400 Bad Request
        mockMvc.perform(patch("/api/v1/developers/{id}", devId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email": null}
                                """))
                .andExpect(status().isBadRequest());

        // Project creation (valid + unknown owner)
        mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Invalid", "ownerId": 9999}
                                """))
                .andExpect(status().isNotFound());

        MvcResult createProjectResult = mockMvc.perform(post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DevConnect",
                                  "description": "Developer collaboration platform",
                                  "requiredSkills": ["Java", "Spring Boot"],
                                  "techStack": ["Spring Boot", "H2"],
                                  "lookingFor": ["Backend"],
                                  "ownerId": %d,
                                  "maxTeamSize": 4,
                                  "status": "OPEN",
                                  "githubUrl": "https://github.com/test/devconnect",
                                  "projectType": "WEB"
                                }
                                """.formatted(devId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerId", is((int) devId)))
                .andExpect(jsonPath("$.createdAt").isNotEmpty())
                .andReturn();

        long projectId = objectMapper.readTree(createProjectResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/{id}", projectId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DevConnect")));

        mockMvc.perform(get("/api/v1/projects/9999"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "spring boot"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/search").param("skill", "go"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/v1/projects/developer/{developerId}", devId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/v1/projects/developer/9999"))
                .andExpect(status().isNotFound());

        // Project PUT
        mockMvc.perform(put("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "DevConnect v2",
                                  "description": "Updated description",
                                  "requiredSkills": ["Java", "Docker"],
                                  "techStack": ["Spring Boot", "PostgreSQL"],
                                  "lookingFor": ["Fullstack"],
                                  "ownerId": %d,
                                  "maxTeamSize": 5,
                                  "status": "ACTIVE",
                                  "githubUrl": "https://github.com/test/devconnect-v2",
                                  "projectType": "API"
                                }
                                """.formatted(devId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("DevConnect v2")))
                .andExpect(jsonPath("$.maxTeamSize", is(5)));

        // Project PATCH
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "PAUSED",
                                  "description": null
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("PAUSED")))
                .andExpect(jsonPath("$.description").value(nullValue()))
                .andExpect(jsonPath("$.title", is("DevConnect v2")))
                .andExpect(jsonPath("$.maxTeamSize", is(5)));

        // Project PATCH invalid nulls -> 400 Bad Request
        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": null}
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/v1/projects/{id}", projectId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"maxTeamSize": null}
                                """))
                .andExpect(status().isBadRequest());
    }
}
