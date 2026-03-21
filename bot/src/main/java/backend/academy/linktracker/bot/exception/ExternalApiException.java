package backend.academy.linktracker.bot.exception;

import lombok.Getter;

@Getter
public class ExternalApiException extends RuntimeException {
    private final String description;
    private final String code;

    public ExternalApiException(String message, String description, String code) {
        this.description = description;
        this.code = code;
        super(message);
    }
}
