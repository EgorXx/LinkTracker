package backend.academy.linktracker.scrapper.concurrency.service;

import backend.academy.linktracker.scrapper.concurrency.dto.ResultLinksUpdates;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import backend.academy.linktracker.scrapper.logging.LogKey;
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
    private final LinkUpdatesService linkUpdatesService;
    private final ThreadPoolTaskExecutor executorAggregatorTasks;
    private final ThreadPoolTaskExecutor executorAggregator;
    private final BlockingQueue<ResultLinksUpdates> blockingQueue;
    private final List<Link> linksToUpdateBuffer;
    private final List<LinkUpdate> linkUpdatesBuffer;
    private static final int THRESHOLD = 50;
    private static final int LIMIT = 100;
    private volatile boolean inputFinished;
    private volatile boolean running;
    private CountDownLatch countDownLatch;

    public LinkUpdatesAggregator(
            SubscribeService subscribeService,
            LinkUpdatesService linkUpdatesService,
            @Qualifier("aggregatorTasksExecutor") ThreadPoolTaskExecutor executorAggregatorTasks,
            @Qualifier("aggregatorExecutor") ThreadPoolTaskExecutor executorAggregator) {
        this.subscribeService = subscribeService;
        this.linkUpdatesService = linkUpdatesService;
        this.executorAggregatorTasks = executorAggregatorTasks;
        this.executorAggregator = executorAggregator;
        this.blockingQueue = new ArrayBlockingQueue<>(LIMIT);
        this.linksToUpdateBuffer = new ArrayList<>();
        this.linkUpdatesBuffer = new ArrayList<>();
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
        linkUpdatesBuffer.clear();
        inputFinished = false;
        running = true;
        executorAggregator.execute(this);
    }

    public void inputFinished() {
        log.atDebug()
                .setMessage("В агрегатор больше не будет поступать данных")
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
        applyUpdates();
    }

    private void processResultLinksUpdates(ResultLinksUpdates resultLinksUpdates) {
        for (var linkToUpdates : resultLinksUpdates.linksUpdates().entrySet()) {
            Link link = linkToUpdates.getKey();
            List<String> descriptions = linkToUpdates.getValue();

            processLinkUpdates(link, descriptions);
        }
    }

    private void processLinkUpdates(Link link, List<String> descriptions) {
        List<Long> chatIds = subscribeService.getChatsByTrackLink(link);

        linksToUpdateBuffer.add(link);

        for (String description : descriptions) {
            linkUpdatesBuffer.add(new LinkUpdate(link.getId(), link.getUrl(), description, chatIds));

            if (linkUpdatesBuffer.size() >= THRESHOLD) {
                applyUpdates();
            }
        }
    }

    private void applyUpdates() {
        List<Link> batchLinks = new ArrayList<>(linksToUpdateBuffer);
        List<LinkUpdate> batchLinkUpdates = new ArrayList<>(linkUpdatesBuffer);

        linkUpdatesService.applyUpdatesAndCreateOutboxEvents(batchLinks, batchLinkUpdates);

        batchLinks.clear();
        batchLinkUpdates.clear();
    }
}
