package dev.michalaniol.github_analytics.client;

public class GitHubRepositoryNotFoundException extends RuntimeException {
    public GitHubRepositoryNotFoundException(String owner, String repo) {
        super("Github repository not found: " + owner + "/" + repo);
    }
}
