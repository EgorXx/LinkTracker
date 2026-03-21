package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.entity.Link;
import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.integration.scrapper.exception.ScrapperException;
import backend.academy.linktracker.bot.integration.scrapper.service.ScrapperService;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class BotService {
    private final TelegramSender telegramSender;
    private final HandlerScrapperExceptionService handlerScrapperExceptionService;
    private final ScrapperService scrapperService;
    private final MessageService messageService;

    public void addTrackLink(Long chatId, String url, String tags) {
        log.atDebug()
                .setMessage("В сервис пришел запрос на добавление в отслеживание ссылки")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.TAGS, tags)
                .log();

        List<String> listTags;

        if (tags == null) {
            listTags = List.of();
        } else {
            listTags = Arrays.stream(tags.split(",")).map(String::strip).toList();
        }

        try {
            Link link = scrapperService.addTrackLink(chatId, url, listTags);
            String message = messageService.buildSaveLinkMessage(link.getUrl(), link.getTags());
            telegramSender.sendMessage(chatId, message);
        } catch (ScrapperException e) {
            handlerScrapperExceptionService.logException(e, chatId, "addTrackLink");
            String message = handlerScrapperExceptionService.resolveMessageLinkException(e);
            telegramSender.sendMessage(chatId, message);
        }
    }

    public void untrackLink(Long chatId, String url) {
        log.atDebug()
                .setMessage("В сервис пришел запрос на удаление ссылки из отслеживания, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.URL, url)
                .log();

        try {
            Link link = scrapperService.deleteTrackLink(chatId, url);
            String message = messageService.buildDeleteLinkMessage(link.getUrl(), link.getTags());
            telegramSender.sendMessage(chatId, message);
        } catch (ScrapperException e) {
            handlerScrapperExceptionService.logException(e, chatId, "untrackLink");
            String message = handlerScrapperExceptionService.resolveMessageLinkException(e);
            telegramSender.sendMessage(chatId, message);
        }
    }

    public void handleUpdates(LinkUpdate linkUpdate) {
        String url = linkUpdate.url();
        List<Long> chatIds = linkUpdate.tgChatIds();
        String description = linkUpdate.description();

        log.atDebug()
                .setMessage("В сервис пришел запрос на обработку обновлений, ")
                .addKeyValue(LogKey.URL, url)
                .addKeyValue(LogKey.DESCRIPTION, description)
                .addKeyValue(LogKey.CHAT_IDS, chatIds)
                .log();

        String message = messageService.buildUpdateUrlMessage(url, description);

        for (Long chatId : chatIds) {
            telegramSender.sendMessage(chatId, message);
        }
    }

    public void registerChat(Long chatId) {
        log.atDebug()
                .setMessage("В сервис пришел запрос на регистрацию чата")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        try {
            scrapperService.registerChat(chatId);
        } catch (ScrapperException e) {
            handlerScrapperExceptionService.logException(e, chatId, "registerChat");
            String message = handlerScrapperExceptionService.resolveMessageChatException(e);
            telegramSender.sendMessage(chatId, message);
        }
    }

    public void deleteChat(Long chatId) {
        log.atDebug()
                .setMessage("В сервис пришел запрос на удаление чата")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        try {
            scrapperService.deleteChat(chatId);
        } catch (ScrapperException e) {
            handlerScrapperExceptionService.logException(e, chatId, "deleteChat");
            String message = handlerScrapperExceptionService.resolveMessageChatException(e);
            telegramSender.sendMessage(chatId, message);
        }
    }

    public void getAllTrackLinks(Long chatId, String tag) {
        log.atDebug()
                .setMessage("В сервис пришел запрос на получение всех отслеживаемых ссылок")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        try {
            List<Link> links = scrapperService.getAllTrackLinks(chatId);

            if (tag == null || tag.isBlank()) {
                List<String> urls = links.stream().map(Link::getUrl).toList();

                String message = messageService.buildGetTrackLinksMessage(urls);
                telegramSender.sendMessage(chatId, message);
            } else {
                log.atDebug()
                        .setMessage("Фильтрация всех отслеживаемых ссылок")
                        .addKeyValue(LogKey.TAG, tag)
                        .log();

                List<String> urls = links.stream()
                        .filter(l -> l.getTags().contains(tag))
                        .map(Link::getUrl)
                        .toList();

                String message = messageService.buildGetTrackLinksByTagMessage(urls, tag);
                telegramSender.sendMessage(chatId, message);
            }

        } catch (ScrapperException e) {
            handlerScrapperExceptionService.logException(e, chatId, "getAllTrackLinks");
            String message = handlerScrapperExceptionService.resolveMessageLinkException(e);
            telegramSender.sendMessage(chatId, message);
        }
    }
}
