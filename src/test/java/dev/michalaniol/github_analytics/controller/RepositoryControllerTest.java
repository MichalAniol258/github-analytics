package dev.michalaniol.github_analytics.controller;

import dev.michalaniol.github_analytics.controller.dto.SnapshotResponse;
import dev.michalaniol.github_analytics.entity.RepositoryEntity;
import dev.michalaniol.github_analytics.entity.RepositorySnapshotEntity;
import dev.michalaniol.github_analytics.service.RepositoryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(RepositoryController.class)
class RepositoryControllerTest {
    @Autowired
    private MockMvc mockMvc;
    @MockitoBean
    private RepositoryService repositoryService;

    @Test
    void shouldReturnRepositorySnapshots() throws Exception {
        RepositoryEntity repo = new RepositoryEntity(
                6296790L, "spring-projects", "spring-boot",
                "spring-projects/spring-boot", "Spring Boot", "Java"
        );

        RepositorySnapshotEntity snapshot1 = new RepositorySnapshotEntity(repo, 76000, 40500, 510, 3100);
        RepositorySnapshotEntity snapshot2 = new RepositorySnapshotEntity(repo, 75000, 40000, 500, 3000);

        when(repositoryService.getRepositorySnapshots("spring-projects", "spring-boot"))
                .thenReturn(List.of(snapshot1, snapshot2));
        mockMvc.perform(get("/api/repositories/spring-projects/spring-boot/snapshots"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(2),
                        jsonPath("$[0].repositoryFullName").value("spring-projects/spring-boot"),
                        jsonPath("$[0].starsCount").value(76000),
                        jsonPath("$[1].starsCount").value(75000)
                );
    }

    @Test
    void shouldCreateRepo() throws Exception {
        RepositoryEntity repo = new RepositoryEntity(
                6296790L,
                "spring-projects",
                "spring-boot",
                "spring-projects/spring-boot",
                "Spring Boot",
                "Java"
        );

        RepositorySnapshotEntity snapshot = new RepositorySnapshotEntity(
                repo,
                75000,
                40000,
                500,
                3000
        );

        when(repositoryService.trackRepository("spring-projects", "spring-boot"))
                .thenReturn(snapshot);
        mockMvc.perform(post("/api/repositories/spring-projects/spring-boot"))
                .andExpectAll(
                        status().isCreated()
                        , jsonPath("$.repositoryFullName").value("spring-projects/spring-boot")
                        , jsonPath("$.starsCount").value(75000)
                        , jsonPath("$.forksCount").value(40000)
                        , jsonPath("$.openIssuesCount").value(500)
                        , jsonPath("$.watchersCount").value(3000));
    }

    @Test
    void shouldGetListOfRepos() throws Exception {
        RepositoryEntity repo = new RepositoryEntity(
                6296790L,
                "spring-projects",
                "spring-boot",
                "spring-projects/spring-boot",
                "Spring Boot",
                "Java"
        );

        RepositoryEntity repo2 = new RepositoryEntity(
                62967910L,
                "grzes",
                "grzesiu",
                "grzesiu-test",
                "Spring Boot",
                "Java"
        );

        List<RepositoryEntity> list = List.of(repo, repo2);

        when(repositoryService.getAllRepositories()).thenReturn(list);
        mockMvc.perform(get("/api/repositories"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.length()").value(2),
                        jsonPath("$[0].fullName").value("spring-projects/spring-boot"),
                        jsonPath("$[1].fullName").value("grzesiu-test")
                );


    }

    @Test
    void shouldGetEmptyList() throws Exception {
        when(repositoryService.getAllRepositories()).thenReturn(List.of());
        mockMvc.perform(get("/api/repositories"))
                .andExpectAll(
                        status().isOk()
                        ,jsonPath("$").isEmpty());

    }


}




