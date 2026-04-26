package backend.academy.linktracker.scrapper.integration.providers.github.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GitHubIssue(
        @JsonProperty("title") String title,
        @JsonProperty("body") String body,
        @JsonProperty("user") User user,
        @JsonProperty("created_at") Instant createdAt,
        @JsonProperty("pull_request") PullRequest pullRequest) {}
