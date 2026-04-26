package backend.academy.linktracker.scrapper.integration.providers.github.client;

import backend.academy.linktracker.scrapper.integration.providers.github.dto.RepoInfo;
import backend.academy.linktracker.scrapper.integration.providers.github.entity.GitHubIssue;
import backend.academy.linktracker.scrapper.integration.providers.github.entity.GitHubResponseIssues;
import backend.academy.linktracker.scrapper.integration.providers.github.exception.GitHubException;
import backend.academy.linktracker.scrapper.integration.providers.github.properties.GithubProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class GitHubHttpClient {

    private final RestClient restClient;
    private final GithubProperties properties;
    private final ObjectMapper objectMapper;

    public GitHubHttpClient(
            RestClient.Builder restClientBuilder, GithubProperties properties, ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.baseUrl(properties.getBaseApiUrl()).build();
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public GitHubResponseIssues getIssues(RepoInfo repoInfo, String eTag, Instant createdAt) {
        try {
            return restClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{owner}/{repo}/issues")
                            .queryParam("since", createdAt.toString())
                            .build(repoInfo.owner(), repoInfo.repo()))
                    .header("Accept", "application/vnd.github+json")
                    .header("Authorization", "Bearer %s".formatted(properties.getToken()))
                    .header("X-GitHub-Api-Version", properties.getApiVersion())
                    .header("If-None-Match", eTag)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(304))) {
                            return new GitHubResponseIssues(new ArrayList<>(), eTag);
                        } else if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200))) {
                            String newLastEtag = response.getHeaders().getETag();

                            List<GitHubIssue> issues =
                                    objectMapper.readValue(response.getBody(), new TypeReference<>() {});

                            return new GitHubResponseIssues(issues, newLastEtag);
                        } else {
                            throw new GitHubException(
                                    "Ошибка отправки запроса на url: %s".formatted(request.getURI()),
                                    "Ошибка проверки обновлений в репозитории",
                                    response.getStatusCode() + "");
                        }
                    });
        } catch (GitHubException e) {
            throw e;
        } catch (Exception _) {
            throw new GitHubException(
                    "Произошла непридвиденная ошибка", "GitHub недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }
}
