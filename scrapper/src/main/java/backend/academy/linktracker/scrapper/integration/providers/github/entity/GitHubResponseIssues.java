package backend.academy.linktracker.scrapper.integration.providers.github.entity;

import java.util.List;

public record GitHubResponseIssues(List<GitHubIssue> issues, String eTag) {}
