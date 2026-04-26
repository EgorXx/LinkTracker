package backend.academy.linktracker.scrapper.integration.providers.github.dto;

import java.time.Instant;

public record GithubLinkPayload(String eTag, Instant lastCreatedAtIssue) {}
