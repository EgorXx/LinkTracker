package backend.academy.linktracker.scrapper.integration.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@Getter
@Setter
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
public class StackOverFlowApiResponse {
    @JsonProperty("items")
    List<StackOverflowQuestion> stackOverflowQuestions;
}
