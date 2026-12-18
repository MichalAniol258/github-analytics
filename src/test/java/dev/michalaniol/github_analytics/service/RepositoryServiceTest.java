package dev.michalaniol.github_analytics.service;

import dev.michalaniol.github_analytics.client.GitHubClient;
import dev.michalaniol.github_analytics.client.dto.GitHubRepositoryResponse;
import dev.michalaniol.github_analytics.entity.RepositoryEntity;
import dev.michalaniol.github_analytics.entity.RepositorySnapshotEntity;
import dev.michalaniol.github_analytics.repository.RepositoryJpaRepository;
import dev.michalaniol.github_analytics.repository.RepositorySnapshotJpaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepositoryServiceTest {
    @Mock
    private GitHubClient gitHubClient;

    @Mock
    private RepositoryJpaRepository repositoryJpaRepository;

    @Mock
    private RepositorySnapshotJpaRepository repositorySnapshotJpaRepository;


    @InjectMocks
    private RepositoryService repositoryService;

    @Test
    void shouldReturnSnapshotsForTrackedRepository() {
        RepositoryEntity repo = new RepositoryEntity(
                6296790L, "spring-projects", "spring-boot",
                "spring-projects/spring-boot", "Spring Boot", "Java"
        );

        RepositorySnapshotEntity snapshot1 = new RepositorySnapshotEntity(repo, 76000, 40500, 510, 3100);
        RepositorySnapshotEntity snapshot2 = new RepositorySnapshotEntity(repo, 75000, 40000, 500, 3000);

        when(repositoryJpaRepository.findByFullName("spring-projects/spring-boot"))
                .thenReturn(Optional.of(repo));
        when(repositorySnapshotJpaRepository.findByRepositoryIdOrderByCapturedAtDesc(repo.getId()))
                .thenReturn(List.of(snapshot1, snapshot2));

        List<RepositorySnapshotEntity> result = repositoryService.getRepositorySnapshots("spring-projects","spring-boot");
        assertEquals(2, result.size());
        assertEquals(76000, result.get(0).getStarsCount());
        assertEquals(75000, result.get(1).getStarsCount())  ;
    }

    @Test
    void shouldThrowExceptionWhenRepositoryNotFound() {
        when(repositoryJpaRepository.findByFullName("unknown/repo"))
                .thenReturn(Optional.empty());
        RepositoryNotFoundException exception = assertThrows(
                RepositoryNotFoundException.class,
                () -> repositoryService.getRepositorySnapshots("unknown", "repo")
        );

        assertEquals("Repository not found in tracking list: unknown/repo", exception.getMessage());
        verifyNoInteractions(repositorySnapshotJpaRepository);
    }

    @Test
    void shouldGetRepositories() {
        RepositoryEntity repo1 = new RepositoryEntity(
                123L,
                "spring-projects",
                "spring-boot",
                "spring-projects/spring-boot",
                "Spring Boot",
                "Java"
        );

        RepositoryEntity repo2 = new RepositoryEntity(
                456L,
                "spring-projects",
                "spring-security",
                "spring-projects/spring-security",
                "Spring Security",
                "Java"
        );

        List<RepositoryEntity> expectedRepositories = List.of(repo1, repo2);

        when(repositoryJpaRepository.findAll()).thenReturn(expectedRepositories);

        List<RepositoryEntity> result = repositoryService.getAllRepositories();

        assertThat(result).hasSize(2);
        assertThat(result).containsExactly(repo1, repo2);

        verify(repositoryJpaRepository).findAll();


    }

    @Test
    void shouldGetEmptyList() {
        List<RepositoryEntity> response = List.of();

        when(repositoryJpaRepository.findAll()).thenReturn(response);

        List<RepositoryEntity> result = repositoryService.getAllRepositories();

        assertThat(result).isEmpty();

        verify(repositoryJpaRepository).findAll();
    }

    @Test
    void shouldSaveNewRepositoryAndSnapshotWhenRepositoryDoesNotExist() {
        GitHubRepositoryResponse response = new GitHubRepositoryResponse(
                123L,
                "spring-boot",
                "spring-projects/spring-boot",
                new GitHubRepositoryResponse.Owner("spring-projects"),
                "Spring Boot",
                "Java",
                75000,
                40000,
                500,
                3000
        );

        when(gitHubClient.getRepository("spring-projects", "spring-boot")).thenReturn(response);
        when(repositoryJpaRepository.findByFullName("spring-projects/spring-boot"))
                .thenReturn(Optional.empty());
        when(repositoryJpaRepository.save(any(RepositoryEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(repositorySnapshotJpaRepository.save(any(RepositorySnapshotEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RepositorySnapshotEntity result = repositoryService.trackRepository("spring-projects", "spring-boot");

        assertThat(result).isNotNull();
        assertThat(result.getRepository().getFullName()).isEqualTo("spring-projects/spring-boot");
        assertThat(result.getStarsCount()).isEqualTo(75000);

        verify(repositoryJpaRepository).save(any(RepositoryEntity.class));
        verify(repositorySnapshotJpaRepository).save(any(RepositorySnapshotEntity.class));
    }

    @Test
    void shouldReuseExistingRepositoryAndSaveOnlySnapshot() {
        GitHubRepositoryResponse response = new GitHubRepositoryResponse(
                123L,
                "spring-boot",
                "spring-projects/spring-boot",
                new GitHubRepositoryResponse.Owner("spring-projects"),
                "Spring Boot",
                "Java",
                76000,
                41000,
                480,
                3050
        );

        RepositoryEntity existingRepo = new RepositoryEntity(
                123L,
                "spring-projects",
                "spring-boot",
                "spring-projects/spring-boot",
                "Spring Boot",
                "Java"
        );

        when(gitHubClient.getRepository("spring-projects", "spring-boot"))
                .thenReturn(response);
        when(repositoryJpaRepository.findByFullName("spring-projects/spring-boot"))
                .thenReturn(Optional.of(existingRepo));
        when(repositorySnapshotJpaRepository.save(any(RepositorySnapshotEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        RepositorySnapshotEntity result = repositoryService.trackRepository("spring-projects", "spring-boot");

        assertThat(result).isNotNull();
        assertThat(result.getRepository()).isSameAs(existingRepo);
        assertThat(result.getStarsCount()).isEqualTo(76000);

        verify(repositoryJpaRepository, never()).save(any(RepositoryEntity.class));
        verify(repositorySnapshotJpaRepository).save(any(RepositorySnapshotEntity.class));
    }
}