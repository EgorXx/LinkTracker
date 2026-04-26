package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.client;

import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverFlowApiQuestionAnswerResponse;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverFlowApiQuestionCommentResponse;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverFlowApiQuestionResponse;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionAnswer;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionComment;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.exception.StackOverflowException;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.properties.StackoverflowProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
@Slf4j
public class StackOverflowClient {
    private final RestClient restClient;
    private final StackoverflowProperties properties;
    private final ObjectMapper objectMapper;

    private static final String ERROR_CHECK_URL = "Ошибка отправки запроса на url: %s";
    private static final String SITE = "site";
    private static final String KEY = "key";
    private static final String ORDER = "order";
    private static final String SORT = "sort";
    private static final String FILTER = "filter";
    private static final String FILTER_QUESTION = "!DE-c9x_0(DMfRA6ArSnqADQz)64)Biy7oFL*Xwm1bjNpSIzCMfC";
    private static final String FILTER_QUESTION_ANSWER = "!1A*t9KtWoAG5e9IChyxX0RZ09HAn";
    private static final String FILTER_QUESTION_COMMENT = "!Ope_M0D*l_vF-nuJ5l6QU9WaC";
    private static final String URL_QUESTIONS = "/questions/{ids}";
    private static final String URL_QUESTION_ANSWERS = "/questions/{ids}/answers";
    private static final String URL_QUESTION_COMMENTS = "/questions/{ids}/comments";

    public StackOverflowClient(
            RestClient.Builder restClientBuilder, StackoverflowProperties properties, ObjectMapper objectMapper) {
        this.restClient = restClientBuilder.baseUrl(properties.getBaseApiUrl()).build();
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    public List<StackOverflowQuestion> getQuestions(List<Long> questionIds) {
        try {
            return restClient
                    .get()
                    .uri(buildUri(URL_QUESTIONS, FILTER_QUESTION, questionIds))
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200))) {
                            StackOverFlowApiQuestionResponse apiResponse =
                                    objectMapper.readValue(response.getBody(), StackOverFlowApiQuestionResponse.class);

                            return apiResponse.stackOverflowQuestions();
                        } else {
                            throw new StackOverflowException(
                                    ERROR_CHECK_URL.formatted(request.getURI()),
                                    "Ошибка получения обновлений для вопроса",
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

    public List<StackOverflowQuestionAnswer> getQuestionAnswers(List<Long> questionIds) {
        try {
            return restClient
                    .get()
                    .uri(buildUri(URL_QUESTION_ANSWERS, FILTER_QUESTION_ANSWER, questionIds))
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200))) {
                            StackOverFlowApiQuestionAnswerResponse apiResponse = objectMapper.readValue(
                                    response.getBody(), StackOverFlowApiQuestionAnswerResponse.class);

                            return apiResponse.stackOverflowQuestionAnswers();
                        } else {
                            throw new StackOverflowException(
                                    ERROR_CHECK_URL.formatted(request.getURI()),
                                    "Ошибка получения обновлений для ответов",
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

    public List<StackOverflowQuestionComment> getQuestionComments(List<Long> questionIds) {
        try {
            return restClient
                    .get()
                    .uri(buildUri(URL_QUESTION_COMMENTS, FILTER_QUESTION_COMMENT, questionIds))
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatusCode.valueOf(200))) {
                            StackOverFlowApiQuestionCommentResponse apiResponse = objectMapper.readValue(
                                    response.getBody(), StackOverFlowApiQuestionCommentResponse.class);

                            return apiResponse.stackOverflowQuestionComments();
                        } else {
                            throw new StackOverflowException(
                                    ERROR_CHECK_URL.formatted(request.getURI()),
                                    "Ошибка получения обновлений для ответов",
                                    response.getStatusCode() + "");
                        }
                    });
        } catch (StackOverflowException e) {
            throw e;
        } catch (Exception _) {
            throw new StackOverflowException(
                    "Произошла непредвиденная ошибка",
                    "StackOverflow недоступен",
                    HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }

    public URI buildUri(String path, String filter, List<Long> questionIds) {
        String ids = questionIds.stream().map(String::valueOf).collect(Collectors.joining(";"));

        return UriComponentsBuilder.fromPath(path)
                .queryParam(SITE, "stackoverflow")
                .queryParam(KEY, properties.getKey())
                .queryParam(ORDER, "desc")
                .queryParam(SORT, "creation")
                .queryParam(FILTER, filter)
                .build(ids);
    }
}
