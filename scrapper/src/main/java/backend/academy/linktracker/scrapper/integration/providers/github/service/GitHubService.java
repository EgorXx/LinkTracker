package backend.academy.linktracker.scrapper.integration.providers.github.service;

import backend.academy.linktracker.scrapper.concurrency.dto.ResultLinksUpdates;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.integration.LinkUpdatesProvider;
import backend.academy.linktracker.scrapper.integration.providers.github.client.GitHubHttpClient;
import backend.academy.linktracker.scrapper.integration.providers.github.dto.GithubLinkPayload;
import backend.academy.linktracker.scrapper.integration.providers.github.dto.RepoInfo;
import backend.academy.linktracker.scrapper.integration.providers.github.entity.GitHubIssue;
import backend.academy.linktracker.scrapper.integration.providers.github.entity.GitHubResponseIssues;
import backend.academy.linktracker.scrapper.integration.providers.github.exception.GitHubException;
import backend.academy.linktracker.scrapper.integration.providers.github.properties.GithubProperties;
import backend.academy.linktracker.scrapper.integration.providers.github.util.UrlParser;
import backend.academy.linktracker.scrapper.logging.LogKey;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class GitHubService implements LinkUpdatesProvider {

    private final GitHubHttpClient gitHubHttpClient;
    private final ObjectMapper objectMapper;
    private final GithubProperties githubProperties;
    private final IssueUpdateDescriptionBuilder issueUpdateDescriptionBuilder;
    private final Instant MIN_DATE = Instant.parse("1970-01-02T00:00:00Z");

    @Override
    public ResultLinksUpdates checkUpdates(List<Link> links) {
        log.atDebug()
                .setMessage("Проверка обновлений для ссылок GitHub")
                .addKeyValue(LogKey.LINKS, links)
                .log();

        Map<Link, List<GitHubIssue>> linkToNewIssues = getLinkWithNewIssues(links);

        Map<Link, List<String>> linkToDescriptionsUpdates = buildDescriptionsUpdatesLinks(linkToNewIssues);

        return new ResultLinksUpdates(linkToDescriptionsUpdates);
    }

    private Map<Link, List<String>> buildDescriptionsUpdatesLinks(Map<Link, List<GitHubIssue>> linkToIssues) {
        Map<Link, List<String>> linkToDescriptionsUpdates = new HashMap<>();

        for (var linkWithIssues : linkToIssues.entrySet()) {
            List<GitHubIssue> issues = linkWithIssues.getValue();
            List<String> descriptionUpdates = issueUpdateDescriptionBuilder.buildDescriptions(issues);
            linkToDescriptionsUpdates.put(linkWithIssues.getKey(), descriptionUpdates);
        }

        return linkToDescriptionsUpdates;
    }

    private Map<Link, List<GitHubIssue>> getLinkWithNewIssues(List<Link> links) {
        Map<Link, List<GitHubIssue>> linkToNewIssues = new HashMap<>();

        for (Link link : links) {
            try {
                GithubLinkPayload linkPayload = parseLinkPayload(link.getPayload());

                GitHubResponseIssues gitHubResponseIssues = fetchGitHubResponseIssues(link, linkPayload);

                List<GitHubIssue> newIssues = fetchNewIssues(gitHubResponseIssues, linkPayload.lastCreatedAtIssue());

                if (!newIssues.isEmpty()) {
                    String newPayload = fetchNewPayload(newIssues, linkPayload, gitHubResponseIssues.eTag());
                    link.setPayload(newPayload);
                    linkToNewIssues.put(link, newIssues);
                }

            } catch (GitHubException e) {
                log.atWarn()
                        .setMessage("Не удалось проверить ссылку на наличие обновлений")
                        .addKeyValue(LogKey.EXCEPTION, e.getClass().getSimpleName())
                        .addKeyValue(LogKey.URL, link.getUrl())
                        .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                        .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                        .addKeyValue(LogKey.HTTP_STATUS, e.getCode())
                        .log();

                // null - означает, что ссылку не удалось проверить
                linkToNewIssues.put(link, null);
            } catch (Exception e) {
                log.atError()
                        .setMessage("Ошибка обработки ссылки")
                        .addKeyValue(LogKey.EXCEPTION, e.getClass().getSimpleName())
                        .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                        .addKeyValue(LogKey.LINK, link)
                        .log();

                linkToNewIssues.put(link, null);
            }
        }

        return linkToNewIssues;
    }

    private GitHubResponseIssues fetchGitHubResponseIssues(Link link, GithubLinkPayload linkPayload) {
        RepoInfo repoInfo = UrlParser.parse(link.getUrl());
        return gitHubHttpClient.getIssues(repoInfo, linkPayload.eTag(), linkPayload.lastCreatedAtIssue());
    }

    private List<GitHubIssue> fetchNewIssues(GitHubResponseIssues gitHubResponseIssues, Instant lastCreatedAtIssue) {
        return gitHubResponseIssues.issues().stream()
                .filter(i -> i.createdAt().isAfter(lastCreatedAtIssue))
                .toList();
    }

    private String fetchNewPayload(List<GitHubIssue> gitHubIssues, GithubLinkPayload oldPayload, String newEtag) {
        Instant newLastCreatedAtIssue = gitHubIssues.stream()
                .map(GitHubIssue::createdAt)
                .max(Comparator.naturalOrder())
                .orElse(oldPayload.lastCreatedAtIssue());

        return serializePayloadToString(new GithubLinkPayload(newEtag, newLastCreatedAtIssue));
    }

    private GithubLinkPayload parseLinkPayload(String payload) {
        try {
            JsonNode node = objectMapper.readTree(payload);

            String eTag = node.has("eTag") ? node.get("eTag").asText() : "";

            String lastCreatedAtIssueStr = node.has("lastCreatedAtIssue")
                    ? node.get("lastCreatedAtIssue").asText()
                    : Instant.now().toString();

            Instant lastCreatedAtIssue = Instant.parse(lastCreatedAtIssueStr);

            return new GithubLinkPayload(eTag, lastCreatedAtIssue);
        } catch (JsonProcessingException | DateTimeParseException e) {
            log.atError()
                    .setMessage("Битые данные, невозможно распарсить payload для ссылки")
                    .addKeyValue(LogKey.PAYLOAD, payload)
                    .log();

            throw new GitHubException(e.getMessage(), "Битые данные payload", HttpStatus.BAD_REQUEST.value() + "");
        }
    }

    @Override
    public boolean isAllowedDomain(String domain) {
        return githubProperties.getDomain().equals(domain);
    }

    @Override
    public String getDomain() {
        return githubProperties.getDomain();
    }

    @Override
    public String initializeLinkPayload(String url) {
        RepoInfo repoInfo = UrlParser.parse(url);

        String eTag = "";
        Instant lastCreatedAtIssue = MIN_DATE;

        GitHubResponseIssues gitHubResponseIssues = gitHubHttpClient.getIssues(repoInfo, eTag, lastCreatedAtIssue);

        Instant newLastCreatedAtIssue = gitHubResponseIssues.issues().stream()
                .map(GitHubIssue::createdAt)
                .max(Comparator.naturalOrder())
                .orElse(lastCreatedAtIssue);

        String newETag = gitHubResponseIssues.eTag();

        try {
            return serializePayloadToString(new GithubLinkPayload(newETag, newLastCreatedAtIssue));
        } catch (IllegalArgumentException e) {
            throw new GitHubException(
                    "Не удалось серилизовать payload",
                    "Ошибка инициализации ссылки из внешнего api",
                    HttpStatus.BAD_GATEWAY.value() + "");
        }
    }

    private String serializePayloadToString(GithubLinkPayload githubLinkPayload) {
        try {
            return objectMapper.writeValueAsString(githubLinkPayload);
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Не удалось сериализовать payload")
                    .addKeyValue(LogKey.ETAG, githubLinkPayload.eTag())
                    .addKeyValue(LogKey.LAST_CREATED_AT_ISSUE, githubLinkPayload.lastCreatedAtIssue())
                    .log();

            throw new IllegalArgumentException("Не удалось сериализовать данные");
        }
    }
}
