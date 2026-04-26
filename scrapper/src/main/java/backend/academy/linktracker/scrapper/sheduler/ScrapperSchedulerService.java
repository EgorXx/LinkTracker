package backend.academy.linktracker.scrapper.sheduler;

import backend.academy.linktracker.scrapper.event.TimeToCheckUpdateEvent;
import lombok.AllArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ScrapperSchedulerService {

    private final ApplicationEventPublisher publisher;

    @Scheduled(fixedDelayString = "${app.scheduler.fixed-delay.in.milliseconds}")
    public void scheduleUpdateCheck() {
        publisher.publishEvent(new TimeToCheckUpdateEvent());
    }
}
