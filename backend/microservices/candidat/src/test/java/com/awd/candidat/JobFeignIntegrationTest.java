package com.awd.candidat;

import com.awd.candidat.client.JobClient;
import com.awd.candidat.dto.JobDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import feign.Request;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Atelier OpenFeign : endpoints de Candidat qui appellent Job.
 * Le client Feign est remplace par un mock : le microservice Job n'a pas besoin de tourner.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
// Atelier Keycloak : ces tests portent sur le metier, ils s'executent en tant qu'admin.
// La securite (401/403, roles Keycloak) est testee dans CandidatSecurityIntegrationTest.
@WithMockUser(roles = "admin")
class JobFeignIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private JobClient jobClient;

    private static final JobDTO JAVA_DEV = new JobDTO(1L, "Java Spring Boot Developer", true);
    private static final JobDTO WEB_DEV = new JobDTO(2L, "Web Developer", false);

    private long createCandidate() throws Exception {
        String json = mvc.perform(post("/api/candidates").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstname\":\"Badia\",\"lastname\":\"Abouhdid\",\"email\":\"badia@example.com\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return mapper.readTree(json).get("id").asLong();
    }

    private static FeignException.NotFound jobNotFound(long id) {
        Request request = Request.create(Request.HttpMethod.GET, "http://localhost:8082/api/jobs/" + id,
                Map.of(), null, StandardCharsets.UTF_8, null);
        return new FeignException.NotFound("404 Not Found", request, null, Map.of());
    }

    @Test
    void scenario1_listsAndFindsJobsThroughFeign() throws Exception {
        when(jobClient.findAll()).thenReturn(List.of(JAVA_DEV, WEB_DEV));
        when(jobClient.findById(1L)).thenReturn(JAVA_DEV);

        mvc.perform(get("/api/candidates/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Java Spring Boot Developer"));

        mvc.perform(get("/api/candidates/jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void scenario1_unknownJobReturns404() throws Exception {
        when(jobClient.findById(99L)).thenThrow(jobNotFound(99));

        mvc.perform(get("/api/candidates/jobs/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Job not found"));
    }

    @Test
    void scenario2_savesAndListsFavoriteJobs() throws Exception {
        when(jobClient.findById(1L)).thenReturn(JAVA_DEV);
        when(jobClient.findById(2L)).thenReturn(WEB_DEV);
        long id = createCandidate();

        mvc.perform(post("/api/candidates/" + id + "/favorite-jobs/2"))
                .andExpect(status().isOk())
                .andExpect(content().string("Job saved as favorite successfully."));
        mvc.perform(post("/api/candidates/" + id + "/favorite-jobs/1"))
                .andExpect(status().isOk());
        // Meme job une 2e fois : pas de doublon (Set)
        mvc.perform(post("/api/candidates/" + id + "/favorite-jobs/1"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/candidates/" + id + "/favorite-jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Java Spring Boot Developer"))
                .andExpect(jsonPath("$[1].name").value("Web Developer"))
                .andExpect(jsonPath("$[1].available").value(false));
    }

    @Test
    void scenario2_unknownJobIsNotSaved() throws Exception {
        when(jobClient.findById(99L)).thenThrow(jobNotFound(99));
        long id = createCandidate();

        mvc.perform(post("/api/candidates/" + id + "/favorite-jobs/99"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Job not found with ID: 99"));

        mvc.perform(get("/api/candidates/" + id + "/favorite-jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void scenario2_unknownCandidateReturns404() throws Exception {
        when(jobClient.findById(1L)).thenReturn(JAVA_DEV);

        mvc.perform(post("/api/candidates/42/favorite-jobs/1"))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/candidates/42/favorite-jobs"))
                .andExpect(status().isNotFound());
    }
}
