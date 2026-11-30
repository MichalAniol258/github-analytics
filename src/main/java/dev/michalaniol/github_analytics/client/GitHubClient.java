package dev.michalaniol.github_analytics.client;

import dev.michalaniol.github_analytics.client.dto.GitHubRepositoryResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class GitHubClient {
    private final RestClient restClient;


    public GitHubClient(RestClient githubRestClient) {
        this.restClient = githubRestClient;
    }

    public GitHubRepositoryResponse getRepository(String owner, String repo) {
        return restClient.get()
                .uri("/repos/{owner}/{repo}", owner, repo)
                .retrieve()
                .onStatus(status -> status.value() == HttpStatus.NOT_FOUND.value(), (request, response) -> {
                    throw new GitHubRepositoryNotFoundException(owner, repo);
                })
                .body(GitHubRepositoryResponse.class);
    }
}
