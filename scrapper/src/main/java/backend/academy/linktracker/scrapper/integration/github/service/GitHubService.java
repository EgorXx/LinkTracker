package backend.academy.linktracker.scrapper.integration.github.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.LogKey;
import backend.academy.linktracker.scrapper.event.LinksUpdateEvent;
import backend.academy.linktracker.scrapper.event.TimeToCheckUpdateEvent;
import backend.academy.linktracker.scrapper.integration.github.client.GitHubHttpClient;
import backend.academy.linktracker.scrapper.integration.github.dto.GithubLinkPayload;
import backend.academy.linktracker.scrapper.integration.github.dto.RepoInfo;
import backend.academy.linktracker.scrapper.integration.github.entity.GitHubEvent;
import backend.academy.linktracker.scrapper.integration.github.entity.GitHubResponseEvents;
import backend.academy.linktracker.scrapper.integration.github.exception.GitHubException;
import backend.academy.linktracker.scrapper.integration.github.properties.GithubProperties;
import backend.academy.linktracker.scrapper.integration.github.util.UrlParser;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class GitHubService {

    private final GitHubHttpClient gitHubHttpClient;
    private final GithubProperties properties;
    private final ObjectMapper mapper;
    private final LinkRepository linkRepository;
    private final GithubProperties githubProperties;
    private final ApplicationEventPublisher applicationEventPublisher;

    @EventListener
    public void checkUpdate(TimeToCheckUpdateEvent event) throws JsonProcessingException {
        List<Link> links = linkRepository.findAllByDomain(properties.getDomain());

        log.atDebug()
                .setMessage("Проверка обновлений для ссылок GitHub")
                .addKeyValue(LogKey.LINKS, links)
                .log();

        List<Link> updateLinks = new ArrayList<>();

        for (Link link : links) {
            try {
                GithubLinkPayload linkPayload = parseLinkPayload(link.getPayload());

                GitHubResponseEvents gitHubResponse = fetchResponse(link, linkPayload);

                List<GitHubEvent> newGitHubEvents = fetchNewEvents(gitHubResponse, linkPayload);

                if (!newGitHubEvents.isEmpty()) {
                    GithubLinkPayload newPayload = fetchNewPayload(newGitHubEvents, linkPayload, gitHubResponse.eTag());

                    updateLinks.add(link);

                    updateLinkPayload(link, newPayload);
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
            }
        }

        if (!updateLinks.isEmpty()) {
            applicationEventPublisher.publishEvent(new LinksUpdateEvent(updateLinks));
        }
    }

    private GitHubResponseEvents fetchResponse(Link link, GithubLinkPayload linkPayload) {
        RepoInfo repoInfo = UrlParser.parse(link.getUrl());

        return gitHubHttpClient.getUpdatesOfRepository(repoInfo, linkPayload.eTag());
    }

    private List<GitHubEvent> fetchNewEvents(GitHubResponseEvents gitHubResponse, GithubLinkPayload linkPayload) {
        return gitHubResponse.events().stream()
                .filter(e -> Long.parseLong(e.id()) > linkPayload.lastEventId())
                .toList();
    }

    private GithubLinkPayload fetchNewPayload(List<GitHubEvent> events, GithubLinkPayload linkPayload, String newETag) {
        Long newLastEventId = events.stream()
                .map(GitHubEvent::id)
                .mapToLong(Long::parseLong)
                .max()
                .orElse(linkPayload.lastEventId());

        return new GithubLinkPayload(newETag, newLastEventId);
    }

    private void updateLinkPayload(Link link, GithubLinkPayload newPayload) {
        String newPayloadString;

        try {
            newPayloadString = mapper.writeValueAsString(newPayload);
            linkRepository.updatePayloadById(link.getId(), newPayloadString);
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Ошибка, невозможно сериализовать payload для ссылки")
                    .addKeyValue(LogKey.LINK, link.getUrl())
                    .addKeyValue(LogKey.ETAG, newPayload.eTag())
                    .addKeyValue(LogKey.LAST_EVENT_ID, newPayload.lastEventId())
                    .log();
        }
    }

    private GithubLinkPayload parseLinkPayload(String payload) {
        String eTag;
        Long lastEventId;

        try {
            JsonNode node = mapper.readTree(payload);

            eTag = node.has("eTag") ? node.get("eTag").asText() : "";
            lastEventId = node.has("lastEventId") ? node.get("lastEventId").asLong() : 0L;
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Битые данные, невозможно распарсить payload для ссылки")
                    .addKeyValue(LogKey.PAYLOAD, payload)
                    .log();

            throw new GitHubException(e.getMessage(), "Битые данные payload", HttpStatus.BAD_REQUEST.value() + "");
        }

        return new GithubLinkPayload(eTag, lastEventId);
    }

    public boolean isAllowedDomain(String domain) {
        return githubProperties.getDomain().equals(domain);
    }

    public String initializeLink(String url) {
        RepoInfo repoInfo = UrlParser.parse(url);

        String eTag = "";
        Long lastEventId = 0L;

        GitHubResponseEvents gitHubResponse = gitHubHttpClient.getUpdatesOfRepository(repoInfo, eTag);

        Long newLastEventId = gitHubResponse.events().stream()
                .map(GitHubEvent::id)
                .mapToLong(Long::parseLong)
                .max()
                .orElse(lastEventId);

        String newETag = gitHubResponse.eTag();

        String curPayload = "";

        try {
            curPayload = mapper.writeValueAsString(new GithubLinkPayload(newETag, newLastEventId));
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Не удалось сериализовать payload")
                    .addKeyValue(LogKey.URL, url)
                    .log();
        }

        return curPayload;
    }
}
