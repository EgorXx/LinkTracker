package backend.academy.linktracker.scrapper.notify.impl;

import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.notify.NotifyService;
import backend.academy.linktracker.scrapper.notify.dto.NotifyLinkUpdateDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.notify",
    name = "type",
    havingValue = "kafka",
    matchIfMissing = true
)
public class KafkaNotifyService implements NotifyService {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    public void handleLinkUpdates(List<NotifyLinkUpdateDto> linkUpdates) {
        for (var update : linkUpdates) {
            LinkUpdate linkUpdate = new LinkUpdate(
                update.link().getId(),
                update.link().getUrl(),
                update.description(),
                update.chatIds()
            );

            kafkaTemplate.send("notifications", String.valueOf(update.link().getId()), linkUpdate)
                .whenComplete((result, e) -> {
                    if (e == null) {
                        log.atDebug()
                            .setMessage("Сообщение успешно отправлено")
                            .addKeyValue("key", update.link().getId())
                            .addKeyValue("partition", result.getRecordMetadata().partition())
                            .addKeyValue("offset", result.getRecordMetadata().offset())
                            .log();
                    } else {
                        log.atWarn()
                            .setMessage("Что-то пошло не так при отправке сообщения в брокер")
                            .addKeyValue(LogKey.EXCEPTION, e)
                            .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                            .log();
                    }
                });
        }
    }
}
