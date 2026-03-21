package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.integration.scrapper.exception.ScrapperException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class HandlerScrapperExceptionService {
    private final MessageService messageService;

    public String resolveMessageChatException(ScrapperException e) {
        return switch (e.getCode()) {
            case "404" -> messageService.get(MessageKey.CHAT_NOT_FOUND);
            case "409" -> messageService.get(MessageKey.CHAT_ALREADY_REGISTER);
            default -> messageService.get(MessageKey.SOMETHING_WRONG);
        };
    }

    public String resolveMessageLinkException(ScrapperException e) {
        return switch (e.getCode()) {
            case "404" -> messageService.get(MessageKey.LINK_NOT_FOUND);
            case "409" -> messageService.get(MessageKey.LINK_ALREADY_TRACK);
            default -> messageService.get(MessageKey.SOMETHING_WRONG);
        };
    }

    public void logException(ScrapperException e, Long chatId, String context) {
        log.atWarn()
                .setMessage("Ошибка при выполнении: {}")
                .addArgument(context)
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                .log();
    }
}
