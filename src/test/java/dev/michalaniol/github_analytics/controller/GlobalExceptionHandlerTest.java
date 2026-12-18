package dev.michalaniol.github_analytics.controller;

import dev.michalaniol.github_analytics.client.GitHubRepositoryNotFoundException;
import dev.michalaniol.github_analytics.service.RepositoryNotFoundException;
import dev.michalaniol.github_analytics.service.RepositoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClientException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RepositoryController.class)
public class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RepositoryService repositoryService;

    @Test
    void shouldReturn404WhenRepositoryNotFound() throws Exception {
        when(repositoryService.trackRepository("spring-projects", "spring-boot"))
                .thenThrow(
                        new GitHubRepositoryNotFoundException("spring-projects", "spring-boot")
                );
        mockMvc.perform(post("/api/repositories/spring-projects/spring-boot"))
                .andExpectAll(
                        status().isNotFound(),
                        jsonPath("$.status").value(404),
                        jsonPath("$.message").value("Github repository not found: spring-projects/spring-boot")
                );
    }

    @Test
    void shouldReturn404WhenTrackedRepositoryNotFound() throws Exception {
        when(repositoryService.getRepositorySnapshots("unknown", "repo"))
                .thenThrow(new RepositoryNotFoundException("unknown", "repo"));

        mockMvc.perform(get("/api/repositories/unknown/repo/snapshots"))
                .andExpectAll(
                        status().isNotFound(),
                        jsonPath("$.status").value(404),
                        jsonPath("$.message").value("Repository not found in tracking list: unknown/repo")
                );
    }
    @Test
    void shouldReturn502WhenGitHubApiFails() throws Exception {
        when(repositoryService.trackRepository("spring-projects", "spring-boot"))
                .thenThrow(new RestClientException("GitHub API is unavailable"));
        mockMvc.perform(post("/api/repositories/spring-projects/spring-boot"))
                .andExpectAll(
                        status().isBadGateway(),
                        jsonPath("$.status").value(502),
                        jsonPath("$.message").value("Failed to fetch data from GitHub API")
                );
    }

    @Test
    void shouldReturn500WhenUnexpectedErrorOccurs() throws Exception {
        when(repositoryService.getAllRepositories())
                .thenThrow(new RuntimeException("Database connection failed"));
        mockMvc.perform(get("/api/repositories"))
                .andExpectAll(
                        status().isInternalServerError(),
                        jsonPath("$.status").value(500),
                        jsonPath("$.message").value("An unexpected error occurred")
                );
    }
}
