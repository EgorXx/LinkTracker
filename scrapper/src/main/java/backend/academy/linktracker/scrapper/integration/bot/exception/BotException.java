package backend.academy.linktracker.scrapper.integration.bot.exception;

import backend.academy.linktracker.scrapper.exception.ExternalApiException;

public class BotException extends ExternalApiException {
    public BotException(String message, String description, String code) {
        super(message, description, code);
    }
}
