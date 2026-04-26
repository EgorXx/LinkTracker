package backend.academy.linktracker.scrapper.concurrency.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.exception.OutboxException;
import backend.academy.linktracker.scrapper.outbox.repository.OutboxEventRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LinkUpdatesService {
    private final OutboxEventRepository outboxEventRepository;
    private final LinkRepository linkRepository;
    private final ObjectMapper objectMapper;

    private static final String TOPIC_NOTIFICATIONS = "notifications";

    @Transactional
    public void applyUpdatesAndCreateOutboxEvents(List<Link> linkToUpdates, List<LinkUpdate> linkUpdates) {
        linkRepository.updateAllPayload(linkToUpdates);


        for (LinkUpdate linkUpdate : linkUpdates) {
            createLinkUpdatedEvent(linkUpdate);
        }
    }

    private void createLinkUpdatedEvent(LinkUpdate linkUpdate) {
        OutboxEvent outboxEvent = OutboxEvent.createNew(TOPIC_NOTIFICATIONS, serialize(linkUpdate));
        outboxEventRepository.save(outboxEvent);
    }

    private String serialize(LinkUpdate linkUpdate) {
        try {
            return objectMapper.writeValueAsString(linkUpdate);
        } catch (JsonProcessingException e) {
            throw new OutboxException("Failed to serialize outbox payload: " + e);
        }
    }
}
