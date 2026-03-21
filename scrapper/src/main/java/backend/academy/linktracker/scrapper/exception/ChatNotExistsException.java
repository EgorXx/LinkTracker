package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatus;

public class ChatNotExistsException extends ScrapperServiceException {
    public ChatNotExistsException(Long chatId) {
        super("Чат id: " + chatId + " не существует", "Чат не существует", HttpStatus.NOT_FOUND.value() + "");
    }
}
