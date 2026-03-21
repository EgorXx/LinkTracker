package backend.academy.linktracker.bot.integration.scrapper.exception;

import backend.academy.linktracker.bot.exception.ExternalApiException;

public class ScrapperException extends ExternalApiException {
    public ScrapperException(String message, String description, String code) {
        super(message, description, code);
    }
}
