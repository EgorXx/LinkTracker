package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StackOverflowQuestion(
        @JsonProperty("owner") Owner owner,
        @JsonProperty("question_id") long questionId,
        @JsonProperty("title") String title,
        @JsonProperty("creation_date") long creationDate) {}
