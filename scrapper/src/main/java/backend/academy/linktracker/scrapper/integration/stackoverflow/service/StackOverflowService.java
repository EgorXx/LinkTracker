package backend.academy.linktracker.scrapper.integration.stackoverflow.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.LogKey;
import backend.academy.linktracker.scrapper.event.LinksUpdateEvent;
import backend.academy.linktracker.scrapper.event.TimeToCheckUpdateEvent;
import backend.academy.linktracker.scrapper.integration.stackoverflow.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.integration.stackoverflow.dto.StackOverflowLinkPayload;
import backend.academy.linktracker.scrapper.integration.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.stackoverflow.exception.StackOverflowException;
import backend.academy.linktracker.scrapper.integration.stackoverflow.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.integration.stackoverflow.util.UrlParser;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class StackOverflowService {
    private final StackOverflowClient client;
    private final LinkRepository linkRepository;
    private final StackoverflowProperties properties;
    private final ObjectMapper objectMapper;
    private final StackoverflowProperties stackoverflowProperties;
    private final ApplicationEventPublisher applicationEventPublisher;

    @EventListener
    public void checkUpdates(TimeToCheckUpdateEvent event) {
        List<Link> links = linkRepository.findAllByDomain(properties.getDomain());

        log.atDebug()
                .setMessage("Проверка обновлений для ссылок StackOverflow")
                .addKeyValue(LogKey.LINKS, links)
                .log();

        Map<Long, StackOverflowQuestion> questionMap = fetchQuestions(links);

        List<Link> updateLinks = new ArrayList<>();

        for (Link link : links) {
            try {
                StackOverflowLinkPayload linkPayload = parseLinkPayload(link);

                fetchQuestionUpdates(questionMap, link, linkPayload).ifPresent(question -> {
                    StackOverflowLinkPayload newLinkPayload = new StackOverflowLinkPayload(question.lastActivityDate());

                    updateLinks.add(link);

                    updateLinkPayload(link, newLinkPayload);
                });
            } catch (Exception e) {
                log.atError()
                        .setMessage("Ошибка обработки ссылки")
                        .addKeyValue("message", e.getMessage())
                        .addKeyValue(LogKey.LINK, link)
                        .log();
            }
        }

        if (!updateLinks.isEmpty()) {
            applicationEventPublisher.publishEvent(new LinksUpdateEvent(updateLinks));
        }
    }

    private void updateLinkPayload(Link link, StackOverflowLinkPayload newPayload) {
        String newPayloadString;

        try {
            newPayloadString = objectMapper.writeValueAsString(newPayload);
            linkRepository.updatePayloadById(link.getId(), newPayloadString);
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Ошибка, невозможно сериализовать payload для ссылки")
                    .addKeyValue(LogKey.URL, link.getUrl())
                    .addKeyValue(LogKey.LAST_ACTIVITY_DATE, newPayload.lastActivityDate())
                    .log();
        }
    }

    private Optional<StackOverflowQuestion> fetchQuestionUpdates(
            Map<Long, StackOverflowQuestion> questionMap, Link link, StackOverflowLinkPayload linkPayload) {
        Long id = UrlParser.parseQuestionId(link.getUrl());

        StackOverflowQuestion question = questionMap.get(id);

        if (question == null) {
            return Optional.empty();
        }

        if (question.lastActivityDate() > linkPayload.lastActivityDate()) {
            return Optional.of(question);
        }

        return Optional.empty();
    }

    private StackOverflowLinkPayload parseLinkPayload(Link link) {
        Long lastActivityDate;

        try {
            JsonNode node = objectMapper.readTree(link.getPayload());
            lastActivityDate =
                    node.has("lastActivityDate") ? node.get("lastActivityDate").asLong() : 0L;
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Битые данные, невозможно распарсить payload для ссылки")
                    .addKeyValue(LogKey.URL, link.getUrl())
                    .addKeyValue(LogKey.PAYLOAD, link.getPayload())
                    .log();

            throw new IllegalArgumentException("Битые данные payload");
        }

        return new StackOverflowLinkPayload(lastActivityDate);
    }

    private Map<Long, StackOverflowQuestion> fetchQuestions(List<Link> links) {
        List<Long> ids = new ArrayList<>();
        Map<Long, StackOverflowQuestion> questionMap = new HashMap<>();

        for (Link link : links) {
            Long id = UrlParser.parseQuestionId(link.getUrl());

            if (id == null) {
                continue;
            }

            ids.add(id);

            if (ids.size() % 50 == 0) {
                fetchAndCollect(ids, questionMap);
            }
        }

        fetchAndCollect(ids, questionMap);

        return questionMap;
    }

    private void fetchAndCollect(List<Long> ids, Map<Long, StackOverflowQuestion> map) {
        if (ids.isEmpty()) return;

        try {
            client.getUpdatesOfQuestion(ids).forEach(q -> map.put(q.questionId(), q));

        } catch (StackOverflowException e) {
            log.atWarn()
                    .setMessage("Не удалось проверить ссылку на наличие обновлений")
                    .addKeyValue(LogKey.EXCEPTION, e.getClass().getSimpleName())
                    .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                    .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                    .addKeyValue(LogKey.HTTP_STATUS, e.getCode())
                    .log();
        }

        ids.clear();
    }

    public boolean isAllowedDomain(String domain) {
        return stackoverflowProperties.getDomain().equals(domain);
    }

    public String initializeLink(String url) {
        Long questionId = UrlParser.parseQuestionId(url);

        List<StackOverflowQuestion> questions = client.getUpdatesOfQuestion(List.of(questionId));

        if (questions.isEmpty()) {
            log.atError()
                    .setMessage("Ошибка, инициализации ссылки, StackOverflow")
                    .log();

            throw new StackOverflowException(
                    "Ошибка, инициализации ссылки",
                    "Возможно ссылка несуществует, неверная или заблокирована",
                    HttpStatus.BAD_REQUEST.value() + "");
        }

        StackOverflowQuestion question = questions.getFirst();

        String curPayload = "";

        try {
            curPayload = objectMapper.writeValueAsString(new StackOverflowLinkPayload(question.lastActivityDate()));
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Не удалось сериализовать payload")
                    .addKeyValue(LogKey.URL, url)
                    .log();
        }

        return curPayload;
    }
}
