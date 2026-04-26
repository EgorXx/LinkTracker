package backend.academy.linktracker.scrapper.concurrency.service;

import backend.academy.linktracker.scrapper.concurrency.dto.KeySetPaginationLink;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.event.TimeToCheckUpdateEvent;
import backend.academy.linktracker.scrapper.integration.LinkUpdatesProvider;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.service.LinkService;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class ScrapperService {
    private final List<LinkUpdatesProvider> linkUpdatesProviders;
    private final LinkUpdatesAggregator linkUpdatesAggregator;
    private final LinkService linkService;
    private final Map<String, KeySetPaginationLink> keySetPaginationLinks = new HashMap<>();
    private final ThreadPoolTaskExecutor executorService;
    private static final int IN_FLIGHT_THREADS = 100;

    @Value("${app.package-size}")
    private int packageSize;

    public ScrapperService(
            List<LinkUpdatesProvider> linkUpdatesProviders,
            LinkUpdatesAggregator linkUpdatesAggregator,
            LinkService linkService,
            @Qualifier("scrapperExecutor") ThreadPoolTaskExecutor executorService) {

        this.linkUpdatesProviders = linkUpdatesProviders;
        this.linkUpdatesAggregator = linkUpdatesAggregator;
        this.linkService = linkService;
        this.executorService = executorService;
    }

    @EventListener
    public void checkUpdates(TimeToCheckUpdateEvent timeToCheckUpdateEvent) {
        linkUpdatesAggregator.beginAggregate();

        linkUpdatesProviders.forEach(provider ->
                keySetPaginationLinks.put(provider.getDomain(), new KeySetPaginationLink(Long.MAX_VALUE, packageSize)));

        log.atDebug()
                .setMessage(
                        "Для провайдеров проставлены keySetPaginationLink, начинается проверка ссылок на наличие обновления")
                .log();

        Deque<CompletableFuture<Void>> futures = new ArrayDeque<>(IN_FLIGHT_THREADS);

        while (!keySetPaginationLinks.isEmpty()) {
            for (LinkUpdatesProvider provider : linkUpdatesProviders) {
                KeySetPaginationLink keyset = keySetPaginationLinks.get(provider.getDomain());

                if (keyset == null) {
                    continue;
                }

                List<Link> links = linkService.getLinksByDomainPagination(
                        provider.getDomain(), keyset.getLastLinkId(), keyset.getSize());

                if (links.isEmpty()) {
                    log.atDebug()
                            .setMessage("Все ссылки для провайдера отправлены на проверку")
                            .addKeyValue(LogKey.DOMAIN, provider.getDomain())
                            .log();

                    keySetPaginationLinks.remove(provider.getDomain());
                    continue;
                }

                CompletableFuture<Void> future = CompletableFuture.supplyAsync(
                                () -> provider.checkUpdates(links), executorService)
                        .thenAccept(linkUpdatesAggregator::enqueue)
                        .exceptionally(e -> {
                            log.atError()
                                    .setMessage(
                                            "Что-то пошло не так, при асинхронном вызове проверки ссылок и добавлении их в очередь агрегатора")
                                    .addKeyValue(LogKey.EXCEPTION, e)
                                    .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                                    .log();

                            return null;
                        });

                futures.removeIf(CompletableFuture::isDone);

                if (futures.size() == IN_FLIGHT_THREADS) {
                    futures.pollFirst().join();
                }

                futures.addLast(future);

                keyset.setLastLinkId(fetchNewLastLinkId(links, keyset.getLastLinkId()));
            }
        }

        log.atDebug()
                .setMessage("Все ссылки отправлены на проверку и на запись в агрегатор")
                .log();

        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        log.atDebug()
                .setMessage(
                        "Все результаты проверки ссылок записаны в агрегатор. Ожидаем, пока агрегатор закончит обработку обновлений...")
                .log();

        linkUpdatesAggregator.inputFinished();
        linkUpdatesAggregator.waitEndProcessing();
        linkUpdatesAggregator.endAggregate();

        log.atDebug().setMessage("Итерация проверки ссылок завершена").log();
    }

    private Long fetchNewLastLinkId(List<Link> links, Long oldLastLinkId) {
        return links.stream().mapToLong(Link::getId).min().orElse(oldLastLinkId);
    }
}
