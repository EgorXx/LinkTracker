package backend.academy.linktracker.scrapper.integration.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StackOverflowQuestion(
        @JsonProperty("question_id") long questionId,
        @JsonProperty("title") String title,
        @JsonProperty("answer_count") int answerCount,
        @JsonProperty("is_answered") boolean isAnswered,
        @JsonProperty("last_activity_date") long lastActivityDate,
        @JsonProperty("last_edit_date") Long lastEditDate,
        @JsonProperty("score") int score,
        @JsonProperty("link") String link) {}
