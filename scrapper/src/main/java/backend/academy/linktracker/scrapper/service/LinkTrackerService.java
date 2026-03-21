package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.LogKey;
import backend.academy.linktracker.scrapper.event.LinksUpdateEvent;
import backend.academy.linktracker.scrapper.exception.ExternalApiException;
import backend.academy.linktracker.scrapper.exception.LinkInvalidFormatException;
import backend.academy.linktracker.scrapper.integration.bot.service.BotService;
import backend.academy.linktracker.scrapper.integration.github.service.GitHubService;
import backend.academy.linktracker.scrapper.integration.stackoverflow.service.StackOverflowService;
import backend.academy.linktracker.scrapper.repository.ChatLinkRepository;
import backend.academy.linktracker.scrapper.util.UrlParser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkTrackerService {
    private final GitHubService gitHubService;
    private final StackOverflowService stackOverflowService;
    private final BotService botService;
    private final ChatLinkRepository chatLinkRepository;

    public Link initializeLink(String url) {
        String domain = UrlParser.parseDomain(url);

        if (domain == null) {
            log.atWarn()
                    .setMessage("Не удалось извлечь domain из ссылки, ")
                    .addKeyValue(LogKey.URL, url)
                    .log();

            throw new LinkInvalidFormatException(url);
        }

        String currentPayload = "";

        try {
            if (gitHubService.isAllowedDomain(domain)) {
                currentPayload = gitHubService.initializeLink(url);
            } else if (stackOverflowService.isAllowedDomain(domain)) {
                currentPayload = stackOverflowService.initializeLink(url);
            } else {
                throw new LinkInvalidFormatException(url);
            }
        } catch (LinkInvalidFormatException e) {
            throw e;
        } catch (ExternalApiException e) {
            log.atWarn()
                    .setMessage("Ошибка инициализации ссылки")
                    .addKeyValue(LogKey.URL, url)
                    .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                    .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                    .addKeyValue(LogKey.CODE, e.getCode())
                    .log();
        }

        return new Link(null, url, domain, currentPayload);
    }

    @EventListener
    public void handleLinkUpdates(LinksUpdateEvent linksUpdateEvent) {
        List<Link> updateLinks = linksUpdateEvent.getLinks();

        log.atDebug()
                .setMessage("Найдены обновления по ссылкам")
                .addKeyValue(LogKey.LINKS, updateLinks)
                .log();

        for (Link link : updateLinks) {
            List<Long> chatIds = chatLinkRepository.findChatIdsByLinkId(link.getId());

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
