package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatus;

public class ChatAlreadyExistsException extends ScrapperServiceException {
    public ChatAlreadyExistsException(Long chatId) {
        super("Чат c id: " + chatId + " уже существует", "Чат уже существует", HttpStatus.CONFLICT.value() + "");
    }
}
