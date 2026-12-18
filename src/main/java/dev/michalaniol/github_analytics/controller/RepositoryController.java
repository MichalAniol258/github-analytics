package dev.michalaniol.github_analytics.controller;

import dev.michalaniol.github_analytics.controller.dto.RepositoryResponse;
import dev.michalaniol.github_analytics.controller.dto.SnapshotResponse;
import dev.michalaniol.github_analytics.entity.RepositoryEntity;
import dev.michalaniol.github_analytics.entity.RepositorySnapshotEntity;
import dev.michalaniol.github_analytics.service.RepositoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/repositories")

public class RepositoryController {
    private final RepositoryService repositoryService;

    public RepositoryController(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @PostMapping("/{owner}/{repo}")
    @ResponseStatus(HttpStatus.CREATED)
    public SnapshotResponse trackRepository(@PathVariable String owner, @PathVariable String repo) {
        RepositorySnapshotEntity snapshot = repositoryService.trackRepository(owner, repo);
        return SnapshotResponse.from(snapshot);
    }

    @GetMapping("/{owner}/{repo}/snapshots")
    @ResponseStatus(HttpStatus.OK)
    public List<SnapshotResponse> getAllRepositorySnapshots(@PathVariable String owner, @PathVariable String repo) {
        List<RepositorySnapshotEntity> repositorySnapshots = repositoryService.getRepositorySnapshots(owner, repo);
        return repositorySnapshots.stream()
                .map(SnapshotResponse::from)
                .toList();
    }


    @GetMapping
    public List<RepositoryResponse> getAllRepositories() {
        List<RepositoryEntity> repository = repositoryService.getAllRepositories();
        return repository.stream()
                .map(RepositoryResponse::from)
                .toList();
    }

}
