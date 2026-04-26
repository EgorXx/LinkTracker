package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StackOverFlowApiQuestionAnswerResponse(
        @JsonProperty("items") List<StackOverflowQuestionAnswer> stackOverflowQuestionAnswers) {}
