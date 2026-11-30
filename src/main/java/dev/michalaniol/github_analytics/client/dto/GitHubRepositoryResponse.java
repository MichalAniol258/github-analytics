package dev.michalaniol.github_analytics.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record GitHubRepositoryResponse(
        Long id,
        String name,
        @JsonProperty("full_name") String fullName,
        Owner owner,
        String description,
        String language,
        @JsonProperty("stargazers_count") int stargazersCount,
        @JsonProperty("forks_count") int forksCount,
        @JsonProperty("open_issues_count") int openIssuesCount,
        @JsonProperty("subscribers_count") int subscribersCount
        ) {

    public record Owner(String login) {}
}