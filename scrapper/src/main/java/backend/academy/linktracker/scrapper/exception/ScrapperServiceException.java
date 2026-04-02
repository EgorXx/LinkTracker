package backend.academy.linktracker.scrapper.exception;

import lombok.Getter;

@Getter
public class ScrapperServiceException extends RuntimeException {
    private final String description;
    private final String code;

    public ScrapperServiceException(String message, String description, String code) {
        this.description = description;
        this.code = code;
        super(message);
    }
}
