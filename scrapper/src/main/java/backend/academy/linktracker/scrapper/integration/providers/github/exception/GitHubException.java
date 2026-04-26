package backend.academy.linktracker.scrapper.integration.providers.github.exception;

import backend.academy.linktracker.scrapper.exception.ExternalApiException;

public class GitHubException extends ExternalApiException {
    public GitHubException(String message, String description, String code) {
        super(message, description, code);
    }
}
