package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StackOverflowQuestionComment(
        @JsonProperty("owner") Owner owner,
        @JsonProperty("post_type") PostType postType,
        @JsonProperty("post_id") Long postId,
        @JsonProperty("creation_date") long creationDate,
        @JsonProperty("body") String bodyMarkdown) {}
