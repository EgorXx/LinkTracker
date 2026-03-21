package backend.academy.linktracker.scrapper.integration.github.client;

import backend.academy.linktracker.scrapper.integration.github.dto.RepoInfo;
import backend.academy.linktracker.scrapper.integration.github.entity.GitHubEvent;
import backend.academy.linktracker.scrapper.integration.github.entity.GitHubResponseEvents;
import backend.academy.linktracker.scrapper.integration.github.exception.GitHubException;
import backend.academy.linktracker.scrapper.integration.github.properties.GithubProperties;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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

    public GitHubResponseEvents getUpdatesOfRepository(RepoInfo repoInfo, String eTag) {
        try {
            return restClient
                    .get()
                    .uri("/repos/{owner}/{repo}/events", repoInfo.owner(), repoInfo.repo())
                    .header("Accept", "application/vnd.github+json")
                    .header("Authorization", "Bearer %s".formatted(properties.getToken()))
                    .header("X-GitHub-Api-Version", properties.getApiVersion())
                    .header("If-None-Match", eTag)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(304))) {
                            return new GitHubResponseEvents(List.of(), eTag);
                        } else if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200))) {
                            String newLastEtag = response.getHeaders().getETag();

                            List<GitHubEvent> events =
                                    objectMapper.readValue(response.getBody(), new TypeReference<>() {});

                            return new GitHubResponseEvents(events, newLastEtag);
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
