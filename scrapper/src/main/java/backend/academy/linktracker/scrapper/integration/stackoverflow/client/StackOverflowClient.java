package backend.academy.linktracker.scrapper.integration.stackoverflow.client;

import backend.academy.linktracker.scrapper.integration.stackoverflow.entity.StackOverFlowApiResponse;
import backend.academy.linktracker.scrapper.integration.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.stackoverflow.exception.StackOverflowException;
import backend.academy.linktracker.scrapper.integration.stackoverflow.properties.StackoverflowProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class StackOverflowClient {
    private final RestClient restClient;
    private final StackoverflowProperties properties;
    private final ObjectMapper objectMapper;

    public StackOverflowClient(
            RestClient.Builder restClientBuilder, StackoverflowProperties properties, ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.baseUrl(properties.getBaseApiUrl()).build();
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public List<StackOverflowQuestion> getUpdatesOfQuestion(List<Long> listIds) {
        String ids = listIds.stream().map(String::valueOf).collect(Collectors.joining(";"));

        try {
            return restClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/questions/{ids}")
                            .queryParam("site", "stackoverflow")
                            .queryParam("key", properties.getKey())
                            .build(ids))
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200))) {
                            StackOverFlowApiResponse apiResponse =
                                    objectMapper.readValue(response.getBody(), StackOverFlowApiResponse.class);

                            return apiResponse.getStackOverflowQuestions();
                        } else {
                            throw new StackOverflowException(
                                    "Ошибка отправки запроса на url: %s".formatted(request.getURI()),
                                    "Ошибка проверки обновлений для вопроса",
                                    response.getStatusCode() + "");
                        }
                    });
        } catch (StackOverflowException e) {
            throw e;
        } catch (Exception _) {
            throw new StackOverflowException(
                    "Произошла непридвиденная ошибка",
                    "StackOverflow недоступен",
                    HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }
}
