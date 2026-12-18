package dev.michalaniol.github_analytics.service;

import dev.michalaniol.github_analytics.client.GitHubClient;
import dev.michalaniol.github_analytics.client.dto.GitHubRepositoryResponse;
import dev.michalaniol.github_analytics.entity.RepositoryEntity;
import dev.michalaniol.github_analytics.entity.RepositorySnapshotEntity;
import dev.michalaniol.github_analytics.repository.RepositoryJpaRepository;
import dev.michalaniol.github_analytics.repository.RepositorySnapshotJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RepositoryService {
    private final GitHubClient gitHubClient;
    private final RepositoryJpaRepository repositoryJpaRepository;
    private final RepositorySnapshotJpaRepository snapshotJpaRepository;

    public RepositoryService(
            GitHubClient gitHubClient,
            RepositoryJpaRepository repositoryJpaRepository,
            RepositorySnapshotJpaRepository snapshotJpaRepository
    ) {
        this.gitHubClient = gitHubClient;
        this.repositoryJpaRepository = repositoryJpaRepository;
        this.snapshotJpaRepository = snapshotJpaRepository;
    }

    @Transactional
    public RepositorySnapshotEntity trackRepository(String owner, String repo) {
        GitHubRepositoryResponse response = gitHubClient.getRepository(owner, repo);

        RepositoryEntity repository = repositoryJpaRepository.findByFullName(response.fullName())
                .orElseGet(() -> {
                    RepositoryEntity newRepo = new RepositoryEntity(
                            response.id(),
                            response.owner().login(),
                            response.name(),
                            response.fullName(),
                            response.description(),
                            response.language()
                    );
                    return repositoryJpaRepository.save(newRepo);
                });
        RepositorySnapshotEntity snapshot = new RepositorySnapshotEntity(
                repository,
                response.stargazersCount(),
                response.forksCount(),
                response.openIssuesCount(),
                response.watchersCount()
        );
        return snapshotJpaRepository.save(snapshot);
    }

    @Transactional(readOnly = true)
    public List<RepositoryEntity> getAllRepositories() {
        return repositoryJpaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RepositorySnapshotEntity> getRepositorySnapshots(String owner, String repo) {
        String fullName = owner + "/" + repo;
        RepositoryEntity repository = repositoryJpaRepository.findByFullName(fullName)
                .orElseThrow(() -> new RepositoryNotFoundException(owner, repo));

        return snapshotJpaRepository.findByRepositoryIdOrderByCapturedAtDesc(repository.getId());
    }
}
