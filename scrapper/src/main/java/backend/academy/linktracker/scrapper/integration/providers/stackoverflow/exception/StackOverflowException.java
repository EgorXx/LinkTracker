package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.exception;

import backend.academy.linktracker.scrapper.exception.ExternalApiException;

public class StackOverflowException extends ExternalApiException {
    public StackOverflowException(String message, String description, String code) {
        super(message, description, code);
    }
}
