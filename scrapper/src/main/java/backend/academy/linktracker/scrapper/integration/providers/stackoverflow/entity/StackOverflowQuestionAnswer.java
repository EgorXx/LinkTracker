package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StackOverflowQuestionAnswer(
        @JsonProperty("owner") Owner owner,
        @JsonProperty("question_id") long questionId,
        @JsonProperty("creation_date") long creationDate,
        @JsonProperty("body_markdown") String bodyMarkdown) {}
