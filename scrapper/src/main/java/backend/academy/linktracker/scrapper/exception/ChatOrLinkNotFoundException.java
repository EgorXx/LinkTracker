package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatus;

public class ChatOrLinkNotFoundException extends ScrapperServiceException {
    public ChatOrLinkNotFoundException(Long chatId, Long linkId) {
        super(
                "Ссылка c id: %s не найдена или чат с id: %s".formatted(linkId, chatId),
                "Чат не существует или ссылка не найдена",
                HttpStatus.NOT_FOUND.value() + "");
    }
}
