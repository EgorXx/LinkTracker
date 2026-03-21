package backend.academy.linktracker.scrapper.integration.github.dto;

public record GithubLinkPayload(String eTag, Long lastEventId) {}
