package backend.academy.linktracker.scrapper.concurrency.service;

import backend.academy.linktracker.scrapper.concurrency.dto.ResultLinksUpdates;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.notify.NotifyService;
import backend.academy.linktracker.scrapper.notify.dto.NotifyLinkUpdateDto;
import backend.academy.linktracker.scrapper.service.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class LinkUpdatesAggregator implements Runnable {
    private final SubscribeService subscribeService;
    private final LinkService linkService;
    private final NotifyService notifyService;
    private final ThreadPoolTaskExecutor executorAggregatorTasks;
    private final ThreadPoolTaskExecutor executorAggregator;
    private final BlockingQueue<ResultLinksUpdates> blockingQueue;
    private final List<Link> linksToUpdateBuffer;
    private final List<NotifyLinkUpdateDto> notifyLinkUpdatesBuffer;
    private static final int THRESHOLD = 50;
    private static final int LIMIT = 100;
    private volatile boolean inputFinished;
    private volatile boolean running;
    private CountDownLatch countDownLatch;

    public LinkUpdatesAggregator(
            SubscribeService subscribeService,
            LinkService linkService,
            NotifyService notifyService,
            @Qualifier("aggregatorTasksExecutor") ThreadPoolTaskExecutor executorAggregatorTasks,
            @Qualifier("aggregatorExecutor") ThreadPoolTaskExecutor executorAggregator) {
        this.subscribeService = subscribeService;
        this.linkService = linkService;
        this.notifyService = notifyService;
        this.executorAggregatorTasks = executorAggregatorTasks;
        this.executorAggregator = executorAggregator;
        this.blockingQueue = new ArrayBlockingQueue<>(LIMIT);
        this.linksToUpdateBuffer = new ArrayList<>();
        this.notifyLinkUpdatesBuffer = new ArrayList<>();
        this.inputFinished = false;
        this.running = false;
        this.countDownLatch = new CountDownLatch(1);
    }

    public void endAggregate() {
        log.atDebug().setMessage("Остановка агрегатора").log();

        running = false;
    }

    public void beginAggregate() {
        log.atDebug().setMessage("Запуск агрегатора").log();

        countDownLatch = new CountDownLatch(1);
        linksToUpdateBuffer.clear();
        notifyLinkUpdatesBuffer.clear();
        inputFinished = false;
        running = true;
        executorAggregator.execute(this);
    }

    public void inputFinished() {
        log.atDebug()
                .setMessage("В агрегатор болльше не будет поступать данных")
                .log();

        this.inputFinished = true;
    }

    public void waitEndProcessing() {
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            log.atError()
                    .setMessage("Ошибка при waitEndProcessing в агрегаторе")
                    .addKeyValue(LogKey.EXCEPTION, e)
                    .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                    .log();
        }
    }

    public void enqueue(ResultLinksUpdates resultLinksUpdates) {
        try {
            blockingQueue.put(resultLinksUpdates);
        } catch (InterruptedException e) {
            log.atWarn().setMessage("resultLinksUpdates не добавлен в очередь").log();
        }
    }

    @Override
    public void run() {
        while (running && Thread.currentThread().isAlive()) {
            try {
                ResultLinksUpdates resultLinksUpdates = blockingQueue.poll(5, TimeUnit.SECONDS);

                if (resultLinksUpdates != null) {
                    log.atDebug()
                            .setMessage("Обнаружен новый resultLinksUpdates, начата его обработка")
                            .addKeyValue("resultLinksUpdates", resultLinksUpdates)
                            .log();

                    processResultLinksUpdates(resultLinksUpdates);
                }

                if (inputFinished && blockingQueue.isEmpty() && countDownLatch.getCount() != 0) {
                    log.atDebug()
                            .setMessage("Данных больше поступать не будет, можно отправлять остатки")
                            .log();

                    flushBuffers();
                    countDownLatch.countDown();
                }
            } catch (InterruptedException e) {
                log.atError()
                        .setMessage("Что-то пошло не так, при агрегации обновлений ссылок")
                        .addKeyValue(LogKey.EXCEPTION, e)
                        .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                        .log();
            }
        }

        log.atDebug()
                .setMessage("Работа агрегатора на данной итерации завершена")
                .log();
    }

    private void flushBuffers() {
        sendNotifyLinkUpdatesAndClear();
        updateLinksAndClearBuffer();
    }

    private void processResultLinksUpdates(ResultLinksUpdates resultLinksUpdates) {
        for (var linkToUpdates : resultLinksUpdates.linksUpdates().entrySet()) {
            Link link = linkToUpdates.getKey();
            List<String> descriptions = linkToUpdates.getValue();

            processLinkUpdates(link);
            processNotifyLinkUpdates(link, descriptions);
        }
    }

    private void processLinkUpdates(Link link) {
        linksToUpdateBuffer.add(link);

        if (linksToUpdateBuffer.size() >= THRESHOLD) {
            updateLinksAndClearBuffer();
        }
    }

    private void processNotifyLinkUpdates(Link link, List<String> descriptions) {
        List<Long> chatIds = subscribeService.getChatsByTrackLink(link);

        for (String description : descriptions) {
            notifyLinkUpdatesBuffer.add(new NotifyLinkUpdateDto(link, chatIds, description));

            if (notifyLinkUpdatesBuffer.size() >= THRESHOLD) {
                sendNotifyLinkUpdatesAndClear();
            }
        }
    }

    private void updateLinksAndClearBuffer() {
        List<Link> batch = new ArrayList<>(linksToUpdateBuffer);
        linksToUpdateBuffer.clear();

        executorAggregatorTasks.execute(() -> linkService.updateAllLinksPayload(new ArrayList<>(batch)));
    }

    private void sendNotifyLinkUpdatesAndClear() {
        List<NotifyLinkUpdateDto> batch = new ArrayList<>(notifyLinkUpdatesBuffer);
        notifyLinkUpdatesBuffer.clear();

        executorAggregatorTasks.execute(() -> notifyService.handleLinkUpdates(batch));
    }
}
