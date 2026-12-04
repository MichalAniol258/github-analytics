package dev.michalaniol.github_analytics.controller.dto;

import dev.michalaniol.github_analytics.entity.RepositoryEntity;


public record RepositoryResponse(
        Long id,
        String owner,
        String name,
        String fullName,
        String description,
        String language
) {
    public static RepositoryResponse from(RepositoryEntity entity) {
        return new RepositoryResponse(
                entity.getId(),
                entity.getOwner(),
                entity.getName(),
                entity.getFullName(),
                entity.getDescription(),
                entity.getPrimaryLanguage()
        );
    }
}