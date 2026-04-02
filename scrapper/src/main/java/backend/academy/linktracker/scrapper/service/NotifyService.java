package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.event.LinksUpdateEvent;
import backend.academy.linktracker.scrapper.exception.ExternalApiException;
import backend.academy.linktracker.scrapper.integration.bot.service.BotService;
import backend.academy.linktracker.scrapper.logging.LogKey;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotifyService {
    private final SubscribeService subscribeService;
    private final BotService botService;

    @EventListener
    public void handleLinkUpdates(LinksUpdateEvent linksUpdateEvent) {
        List<Link> updateLinks = linksUpdateEvent.getLinks();

        log.atDebug()
                .setMessage("Найдены обновления по ссылкам")
                .addKeyValue(LogKey.LINKS, updateLinks)
                .log();

        for (Link link : updateLinks) {
            List<Long> chatIds = subscribeService.getChatsByTrackLink(link);

            try {
                botService.sendUpdates(link, chatIds, "что-то обновилось");
            } catch (ExternalApiException e) {
                log.atWarn()
                        .setMessage("Ошибка отправки обновления")
                        .addKeyValue(LogKey.LINK, link)
                        .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                        .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                        .addKeyValue(LogKey.CODE, e.getCode())
                        .log();
            }
        }
    }
}
