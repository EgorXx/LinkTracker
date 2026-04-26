package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.entity.SubscribeView;
import backend.academy.linktracker.scrapper.exception.ExternalApiException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackException;
import backend.academy.linktracker.scrapper.exception.LinkInvalidFormatException;
import backend.academy.linktracker.scrapper.exception.ScrapperServiceException;
import backend.academy.linktracker.scrapper.integration.LinkUpdatesProvider;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.util.UrlParser;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkTrackerService {
    private final SubscribeService subscribeService;
    private final ChatService chatService;
    private final LinkService linkService;
    private final List<LinkUpdatesProvider> linkUpdatesProviders;

    @Transactional(readOnly = true)
    public ListLinksResponse getAllTrackChatLinks(Long chatId) {
        log.atDebug()
                .setMessage("Получение всех ссылок для чата")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        chatService.getChatOrThrow(chatId);

        List<SubscribeView> subscribeViews = subscribeService.getSubscribeViewsByChatId(chatId);

        List<LinkResponse> linkResponses = subscribeViews.stream()
                .map(s -> new LinkResponse(s.getLinkId(), s.getUrl(), s.getTags()))
                .toList();

        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    public ListLinksResponse getAllTrackChatLinksByTag(Long chatId, String tag) {
        log.atDebug()
                .setMessage("Получение всех ссылок для чата по тегу")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.TAG, tag)
                .log();

        chatService.getChatOrThrow(chatId);

        List<SubscribeView> subscribeViews = subscribeService.getSubscribeViewsByChatIdAndTag(chatId, tag);

        List<LinkResponse> linkResponses = subscribeViews.stream()
                .map(s -> new LinkResponse(s.getLinkId(), s.getUrl(), s.getTags()))
                .toList();

        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    @Transactional
    public LinkResponse trackLink(Long chatId, AddLinkRequest addLinkRequest) {
        String url = addLinkRequest.link();
        List<String> tags = addLinkRequest.tags();

        log.atDebug()
                .setMessage("Добавление новой ссылки")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.TAGS, tags)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        chatService.getChatOrThrow(chatId);

        Link link;

        try {
            link = linkService.addLink(initializeLink(url));
        } catch (Exception e) {
            throw new ScrapperServiceException(
                    e.getMessage(),
                    "Ошибка добавления ссылки в остлеживание",
                    HttpStatus.INTERNAL_SERVER_ERROR.value() + "");
        }

        Long linkId = link.getId();

        if (subscribeService.existsSubscribe(chatId, linkId)) {
            log.atWarn()
                    .setMessage("Ссылка уже отслеживается")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .addKeyValue(LogKey.LINK_ID, linkId)
                    .log();

            throw new LinkAlreadyTrackException(url);
        }

        subscribeService.subscribe(chatId, linkId, tags);

        log.atDebug()
                .setMessage("Ссылка успешно добавлена")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.TAGS, tags)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        return new LinkResponse(linkId, url, tags);
    }

    @Transactional
    public LinkResponse untrackLink(Long chatId, RemoveLinkRequest removeLinkRequest) {
        String url = removeLinkRequest.link();

        log.atDebug()
                .setMessage("Удаление остлеживания ссылки")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        chatService.getChatOrThrow(chatId);

        Link linkToRemove = linkService.getLinkOrThrow(url);

        Long linkIdRemovedLink = linkToRemove.getId();
        String urlRemovedLink = linkToRemove.getUrl();

        Subscribe subscribe = subscribeService.getSubscribeOrThrow(chatId, linkIdRemovedLink);

        List<String> tagsRemovedLink = new ArrayList<>(subscribe.getTags());

        subscribeService.unsubscribe(chatId, linkIdRemovedLink);

        if (!subscribeService.existsSubscribeOnLink(linkToRemove)) {
            log.atDebug()
                    .setMessage("Ссылку больше никто не отслеживает, полностью удаляем ее")
                    .addKeyValue(LogKey.LINK, linkToRemove)
                    .log();

            linkService.removeLink(linkToRemove);
        }

        return new LinkResponse(linkIdRemovedLink, urlRemovedLink, tagsRemovedLink);
    }

    private Link initializeLink(String url) {
        Link link = linkService.getLinkByUrl(url).orElse(null);
        if (link != null) {
            return link;
        }

        String domain = UrlParser.parseDomain(url);

        if (domain == null) {
            log.atWarn()
                    .setMessage("Не удалось извлечь domain из ссылки, ")
                    .addKeyValue(LogKey.URL, url)
                    .log();

            throw new LinkInvalidFormatException(url);
        }

        String currentPayload = null;

        for (LinkUpdatesProvider provider : linkUpdatesProviders) {
            if (provider.isAllowedDomain(domain)) {

                try {
                    currentPayload = provider.initializeLinkPayload(url);
                } catch (ExternalApiException e) {
                    log.atWarn()
                            .setMessage("Ошибка инициализации ссылки")
                            .addKeyValue(LogKey.URL, url)
                            .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                            .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                            .addKeyValue(LogKey.CODE, e.getCode())
                            .log();

                    throw e;
                }

                break;
            }
        }

        if (currentPayload == null) {
            throw new LinkInvalidFormatException("Не удалось найти нужного provider для инициализации ссылки");
        }

        return new Link(null, url, domain, currentPayload);
    }
}
