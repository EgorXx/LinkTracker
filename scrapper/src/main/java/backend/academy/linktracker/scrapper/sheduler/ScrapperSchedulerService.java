package backend.academy.linktracker.scrapper.sheduler;

import backend.academy.linktracker.scrapper.event.TimeToCheckOutboxProcess;
import backend.academy.linktracker.scrapper.event.TimeToCheckUpdateEvent;
import backend.academy.linktracker.scrapper.event.TimeToClearSuccessfulOutboxEvent;
import backend.academy.linktracker.scrapper.logging.LogKey;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class ScrapperSchedulerService {

    private final ApplicationEventPublisher publisher;

    @Scheduled(fixedDelayString = "${app.scheduler.scrapper.fixed-delay.in.milliseconds}")
    public void scheduleUpdateCheck() {
        log.atInfo()
            .setMessage("Запущена задача проверки обновлений")
            .addKeyValue(LogKey.THREAD, Thread.currentThread().getName())
            .log();

        publisher.publishEvent(new TimeToCheckUpdateEvent());
    }

    @Scheduled(fixedDelayString = "${app.scheduler.outbox.fixed-delay.in.milliseconds}")
    public void scheduleOutboxProcess() {
        log.atInfo()
            .setMessage("Запущена задача обработки OutboxEvents")
            .addKeyValue(LogKey.THREAD, Thread.currentThread().getName())
            .log();

        publisher.publishEvent(new TimeToCheckOutboxProcess());
    }

    @Scheduled(fixedDelayString = "${app.scheduler.outbox.fixed-delay.in.milliseconds}")
    public void scheduleClearSuccessfulOutboxEvent() {
        log.atInfo()
            .setMessage("Запущена задача очистки OutboxEvents")
            .addKeyValue(LogKey.THREAD, Thread.currentThread().getName())
            .log();

        publisher.publishEvent(new TimeToClearSuccessfulOutboxEvent());
    }
}
