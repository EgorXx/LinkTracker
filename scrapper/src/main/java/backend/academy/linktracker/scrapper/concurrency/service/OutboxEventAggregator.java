package backend.academy.linktracker.scrapper.concurrency.service;

import backend.academy.linktracker.scrapper.event.TimeToCheckOutboxProcess;
import backend.academy.linktracker.scrapper.event.TimeToClearSuccessfulOutboxEvent;
import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.notify.NotifyService;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxStatus;
import backend.academy.linktracker.scrapper.outbox.exception.OutboxException;
import backend.academy.linktracker.scrapper.outbox.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxEventAggregator {
    private final OutboxEventRepository outboxEventRepository;
    private final NotifyService notifyService;
    private final ObjectMapper objectMapper;

    private static final int LIMIT_ATTEMPTS = 2;

    @EventListener
    @Transactional
    public void processOutbox(TimeToCheckOutboxProcess event) {
        List<OutboxEvent> outboxEvents = outboxEventRepository.findByOutboxStatusIn(
            List.of(OutboxStatus.NEW, OutboxStatus.FAILED)
        );

        for (OutboxEvent outboxEvent : outboxEvents) {
            LinkUpdate linkUpdate = deserialize(outboxEvent.getPayload());

            if (outboxEvent.getOutboxStatus() == OutboxStatus.NEW) {
                processSendEvent(outboxEvent, linkUpdate);
                continue;
            }

            if (outboxEvent.getOutboxStatus() == OutboxStatus.FAILED) {
                processFailedEvent(outboxEvent, linkUpdate);
            }
        }
    }

    private void processSendEvent(OutboxEvent outboxEvent, LinkUpdate linkUpdate) {
        try {
            notifyService.handleLinkUpdates(linkUpdate);
            outboxEvent.setOutboxStatus(OutboxStatus.SENT);
        } catch (Exception e) {
            log.atWarn()
                .setMessage("Не удалось отправить событие")
                .addKeyValue(LogKey.LINK_UPDATE, linkUpdate)
                .addKeyValue(LogKey.TOPIC, outboxEvent.getTopic())
                .log();

            outboxEvent.setOutboxStatus(OutboxStatus.FAILED);
        }

        outboxEvent.incrementAttempts();
        outboxEvent.setUpdatedAt(Instant.now());
    }

    private void processFailedEvent(OutboxEvent outboxEvent, LinkUpdate linkUpdate) {
        if (outboxEvent.getAttempts() >= LIMIT_ATTEMPTS) {
            log.atError()
                .setMessage("Не удалось отправить событие в брокер, превышен лимит количества отправок")
                .addKeyValue(LogKey.TOPIC, outboxEvent.getTopic())
                .addKeyValue(LogKey.ATTEMPTS, outboxEvent.getAttempts())
                .addKeyValue(LogKey.LINK_UPDATE, linkUpdate)
                .log();

            outboxEventRepository.delete(outboxEvent);
        } else {
            processSendEvent(outboxEvent, linkUpdate);
        }
    }

    @EventListener
    @Transactional
    public void clearOutboxEvent(TimeToClearSuccessfulOutboxEvent event) {
        List<OutboxEvent> outboxEvents = outboxEventRepository.findByOutboxStatus(OutboxStatus.SENT);

        log.info("Получение успешных событий и их удаление: {}", outboxEvents);

        outboxEventRepository.deleteAll(outboxEvents);
    }

    private LinkUpdate deserialize(String payload) {
        try {
            return objectMapper.readValue(payload, LinkUpdate.class);
        } catch (JsonProcessingException e) {
            throw new OutboxException("Failed to deserialize outbox payload: " + e);
        }
    }
}
