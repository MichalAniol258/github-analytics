package dev.michalaniol.github_analytics.client;

import dev.michalaniol.github_analytics.client.dto.GitHubRepositoryResponse;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GitHubApiClientTest {
    private MockRestServiceServer mockServer;
    private GitHubClient client;

    @BeforeEach
    void setup() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        client = new GitHubClient(builder.baseUrl("https://api.github.com").build());
    }

    @Test
    void shouldFetchAndParseRepository() {
        String jsonResponse= """
                {
                  "id": 6296790,
                  "name": "spring-boot",
                  "full_name": "spring-projects/spring-boot",
                  "owner": {
                    "login": "spring-projects"
                  },
                  "description": "Spring Boot",
                  "language": "Java",
                  "stargazers_count": 75000,
                  "forks_count": 40500,
                  "open_issues_count": 450,
                  "subscribers_count": 3300,
                  "ignored_extra_field": "powinno zostac zignorowane"
                }
                """;

        mockServer.expect(requestTo("https://api.github.com/repos/spring-projects/spring-boot"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(jsonResponse, MediaType.APPLICATION_JSON));

        GitHubRepositoryResponse response = client.getRepository("spring-projects", "spring-boot");

        assertThat(response.id()).isEqualTo(6296790L);
        assertThat(response.name()).isEqualTo("spring-boot");
        assertThat(response.fullName()).isEqualTo("spring-projects/spring-boot");
        assertThat(response.owner().login()).isEqualTo("spring-projects");
        assertThat(response.description()).isEqualTo("Spring Boot");
        assertThat(response.language()).isEqualTo("Java");
        assertThat(response.stargazersCount()).isEqualTo(75000);
        assertThat(response.forksCount()).isEqualTo(40500);
        assertThat(response.openIssuesCount()).isEqualTo(450);
        assertThat(response.subscribersCount()).isEqualTo(3300);

        mockServer.verify();
    }

    @Test
    void shouldThrowNotFoundExceptionWhenRepositoryDoesNotExist() {
        mockServer.expect(requestTo("https://api.github.com/repos/spring-projects/not-exists"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withResourceNotFound());

        assertThatThrownBy(() -> client.getRepository("spring-projects", "not-exists"))
                .isInstanceOf(GitHubRepositoryNotFoundException.class)
                .hasMessageContaining("spring-projects/not-exists");
    }

}