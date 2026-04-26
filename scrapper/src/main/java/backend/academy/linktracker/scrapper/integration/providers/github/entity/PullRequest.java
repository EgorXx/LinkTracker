package backend.academy.linktracker.scrapper.integration.providers.github.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PullRequest(@JsonProperty("url") String url) {}
