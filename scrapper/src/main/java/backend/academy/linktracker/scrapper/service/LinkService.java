package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.entity.ChatLink;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.LogKey;
import backend.academy.linktracker.scrapper.exception.ChatNotExistsException;
import backend.academy.linktracker.scrapper.exception.ChatOrLinkNotFoundException;
import backend.academy.linktracker.scrapper.exception.LinkAlreadyTrackException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.repository.ChatLinkRepository;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class LinkService {
    private final ChatLinkRepository chatLinkRepository;
    private final ChatRepository chatRepository;
    private final LinkRepository linkRepository;
    private final LinkTrackerService linkTrackerService;

    public ListLinksResponse getAllTrackChatlinks(Long chatId) {
        log.atDebug()
                .setMessage("Получение всех ссылок для чата")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        chatRepository.findByChatId(chatId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Чат с таким chatId не существует")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            return new ChatNotExistsException(chatId);
        });

        List<ChatLink> chatLinks = chatLinkRepository.findALlByChatId(chatId);

        List<LinkResponse> linkResponses = new ArrayList<>();

        for (ChatLink chatLink : chatLinks) {
            Link link = linkRepository.findById(chatLink.getLinkId()).orElseThrow(() -> {
                log.atWarn()
                        .setMessage("Ссылка по id не найдена")
                        .addKeyValue(LogKey.LINK_ID, chatLink.getLinkId())
                        .log();

                return new LinkNotFoundException(chatLink.getLinkId());
            });

            linkResponses.add(new LinkResponse(link.getId(), link.getUrl(), chatLink.getTags()));
        }

        return new ListLinksResponse(linkResponses, linkResponses.size());
    }

    public LinkResponse trackLink(Long chatId, AddLinkRequest addLinkRequest) {
        String url = addLinkRequest.link();
        List<String> tags = addLinkRequest.tags();

        log.atDebug()
                .setMessage("Добавление новой ссылки")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.TAGS, tags)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        chatRepository.findByChatId(chatId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Чат не существует, ")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            return new ChatNotExistsException(chatId);
        });

        Link link = linkRepository.findByUrl(url).orElseGet(() -> {
            log.atDebug()
                    .setMessage(
                            "Ссылка с таким url еще не существует, сначала сохраняется ссылка и определяется ее payload")
                    .addKeyValue(LogKey.URL, url)
                    .log();

            Link link1 = linkTrackerService.initializeLink(url);

            return linkRepository.save(link1);
        });

        Long linkId = link.getId();

        if (chatLinkRepository.findByChatIdAndLinkId(chatId, linkId).isPresent()) {
            log.atWarn()
                    .setMessage("Ссылка уже отслеживается")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            throw new LinkAlreadyTrackException(url);
        }

        chatLinkRepository.save(new ChatLink(chatId, linkId, tags));

        log.atDebug()
                .setMessage("Ссылка успешно добавлена")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.TAGS, tags)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        return new LinkResponse(linkId, url, tags);
    }

    public LinkResponse untrackLink(Long chatId, RemoveLinkRequest removeLinkRequest) {
        String url = removeLinkRequest.link();

        log.atDebug()
                .setMessage("Удаление остлеживания ссылки")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        chatRepository.findByChatId(chatId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Чат не существует, ")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            return new ChatNotExistsException(chatId);
        });

        Link linkToRemove = linkRepository.findByUrl(url).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Ссылка по url не найдена")
                    .addKeyValue(LogKey.URL, url)
                    .log();

            return new LinkNotFoundException(url);
        });

        Long linkId = linkToRemove.getId();

        ChatLink chatLink = chatLinkRepository
                .findByChatIdAndLinkId(chatId, linkId)
                .orElseThrow(() -> new ChatOrLinkNotFoundException(chatId, linkId));

        chatLinkRepository.removeByChatIdAndLinkId(chatId, linkId);

        if (!chatLinkRepository.existsByLinkId(linkId)) {
            log.atDebug()
                    .setMessage("Ссылку больше никто не отслеживает, полностью удаляем ее")
                    .addKeyValue(LogKey.LINK, linkToRemove)
                    .log();

            linkRepository.removeById(linkId);
        }

        return new LinkResponse(linkId, linkToRemove.getUrl(), chatLink.getTags());
    }
}
