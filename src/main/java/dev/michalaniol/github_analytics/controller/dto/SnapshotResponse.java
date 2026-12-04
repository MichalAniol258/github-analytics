package dev.michalaniol.github_analytics.controller.dto;

import dev.michalaniol.github_analytics.entity.RepositorySnapshotEntity;

import java.time.Instant;


public record SnapshotResponse(
        Long id,
        String repositoryFullName,
        int starsCount,
        int forksCount,
        int openIssuesCount,
        int watchersCount,
        Instant capturedAt
) {
    public static SnapshotResponse from(RepositorySnapshotEntity entity) {
        return new SnapshotResponse(
                entity.getId(),
                entity.getRepository().getFullName(),
                entity.getStarsCount(),
                entity.getForksCount(),
                entity.getOpenIssuesCount(),
                entity.getWatchersCount(),
                entity.getCapturedAt()
        );
    }
}