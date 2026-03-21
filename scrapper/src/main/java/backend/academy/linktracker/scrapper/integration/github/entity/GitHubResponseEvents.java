package backend.academy.linktracker.scrapper.integration.github.entity;

import java.util.List;

public record GitHubResponseEvents(List<GitHubEvent> events, String eTag) {}
