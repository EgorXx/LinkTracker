package backend.academy.linktracker.bot.kafka;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.service.BotService;
import backend.academy.linktracker.bot.validator.LinkUpdateValidator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsumerNotification {
    private final BotService botService;
    private final LinkUpdateValidator validator;

    @KafkaListener(topics = "notifications", groupId = "bot_group")
    public void listenLinkUpdate(ConsumerRecord<String, LinkUpdate> record) {
        log.atInfo()
            .setMessage("Пришло обновление LinkUpdate из брокера")
            .addKeyValue(LogKey.LINK_UPDATE, record.value())
            .addKeyValue(LogKey.PARTITION, record.partition())
            .addKeyValue(LogKey.TOPIC, record.topic())
            .log();

        validator.validate(record.value());

        botService.handleUpdates(record.value());
    }

    @KafkaListener(topics = "notifications-dlt", groupId = "bot_group_dlt")
    public void listenDlt(
        @Payload LinkUpdate payload,
        @Header(KafkaHeaders.DLT_EXCEPTION_FQCN) String exceptionClass,
        @Header(KafkaHeaders.DLT_EXCEPTION_MESSAGE) String exceptionMessage,
        @Header(KafkaHeaders.DLT_ORIGINAL_TOPIC) String originalTopic,
        @Header(KafkaHeaders.DLT_ORIGINAL_PARTITION) int originalPartition
    ) {
        log.atError()
            .setMessage("Не удалось обработать обновление LinkUpdate из брокера")
            .addKeyValue(LogKey.LINK_UPDATE, payload)
            .addKeyValue(LogKey.EXCEPTION, exceptionClass)
            .addKeyValue(LogKey.EXCEPTION_MESSAGE, exceptionMessage)
            .addKeyValue(LogKey.TOPIC, originalTopic)
            .addKeyValue(LogKey.PARTITION, originalPartition)
            .log();
    }
}
