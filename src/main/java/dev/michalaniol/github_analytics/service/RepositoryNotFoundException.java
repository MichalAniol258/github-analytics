package dev.michalaniol.github_analytics.service;

public class RepositoryNotFoundException extends RuntimeException{
    public RepositoryNotFoundException(String owner, String repo) {
        super("Repository not found in tracking list: " + owner + "/" + repo);
    }
}