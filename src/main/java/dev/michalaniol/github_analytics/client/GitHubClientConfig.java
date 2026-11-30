package dev.michalaniol.github_analytics.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;


@Configuration
public class GitHubClientConfig {

    @Bean
    RestClient githubRestClient(
            RestClient.Builder builder,
            @Value("${github.api.base-url}") String baseUrl,
            @Value("${github.api.token:}") String token
    ) {
        RestClient.Builder configured = builder
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader("X-Github-Api-Version", "2022-11-28")
                .defaultHeader(HttpHeaders.USER_AGENT, "github-analytics");

        if (token != null && !token.isBlank()) {
            configured.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }

        return configured.build();
    }
}