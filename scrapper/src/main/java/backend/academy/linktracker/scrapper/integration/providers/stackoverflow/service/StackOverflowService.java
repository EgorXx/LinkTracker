package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.service;

import backend.academy.linktracker.scrapper.concurrency.dto.ResultLinksUpdates;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.integration.LinkUpdatesProvider;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.dto.StackOverflowLinkPayload;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionAnswer;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionComment;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionDetails;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.exception.StackOverflowException;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.properties.StackoverflowProperties;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.util.UrlParser;
import backend.academy.linktracker.scrapper.logging.LogKey;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class StackOverflowService implements LinkUpdatesProvider {
    private final StackOverflowClient client;
    private final ObjectMapper objectMapper;
    private final StackoverflowProperties stackoverflowProperties;
    private final QuestionService questionService;
    private final QuestionAnswerService questionAnswerService;
    private final QuestionCommentService questionCommentService;
    private final QuestionUpdateDescriptionBuilder questionUpdateDescriptionBuilder;
    private static final int THRESHOLD = 100;

    @Override
    public ResultLinksUpdates checkUpdates(List<Link> links) {
        log.atDebug()
                .setMessage("Проверка обновлений для ссылок StackOverflow")
                .addKeyValue(LogKey.LINKS, links)
                .log();

        Map<Long, StackOverflowQuestionDetails> detailquestionsMap = fetchDetailQuestions(links);

        Map<Link, StackOverflowQuestionDetails> linkToQuestionDetails =
                mergeLinkWithQuestionAndAnalyzeUpdates(detailquestionsMap, links);

        Map<Link, List<String>> linkToDescriptionsUpdates = buildDescriptionsUpdatesLinks(linkToQuestionDetails);

        return new ResultLinksUpdates(linkToDescriptionsUpdates);
    }

    private Map<Link, List<String>> buildDescriptionsUpdatesLinks(
            Map<Link, StackOverflowQuestionDetails> linkToQuestionDetails) {
        Map<Link, List<String>> linkToDescriptionsUpdates = new HashMap<>();

        for (var linkToQuestion : linkToQuestionDetails.entrySet()) {
            List<String> descriptions = questionUpdateDescriptionBuilder.buildDescriptions(linkToQuestion.getValue());
            linkToDescriptionsUpdates.put(linkToQuestion.getKey(), descriptions);
        }

        return linkToDescriptionsUpdates;
    }

    private Map<Link, StackOverflowQuestionDetails> mergeLinkWithQuestionAndAnalyzeUpdates(
            Map<Long, StackOverflowQuestionDetails> detailquestionsMap, List<Link> links) {
        Map<Link, StackOverflowQuestionDetails> linkToQuestionDetails = new HashMap<>();

        for (Link link : links) {
            try {
                Long questionId = UrlParser.parseQuestionId(link.getUrl());

                StackOverflowQuestionDetails questionDetails = detailquestionsMap.get(questionId);

                if (questionDetails == null) {
                    log.atWarn()
                            .setMessage("Не удалось проверить ссылку на наличие обновлений")
                            .addKeyValue(LogKey.LINK, link)
                            .log();

                    // null - значит проверить ссылку не удалось
                    linkToQuestionDetails.put(link, null);
                    continue;
                }

                StackOverflowLinkPayload linkPayload = parseLinkPayload(link);

                questionAnswerService.filterUpdate(questionDetails.answers(), linkPayload.answerCreationDate());
                questionCommentService.filterUpdate(questionDetails.comments(), linkPayload.commentCreationDate());

                // Если нет обновлений по ссылке (но ее удалось проверить), то пропускаем
                if (!linkHasUpdates(questionDetails)) {
                    continue;
                }

                String newPayload = fetchNewLinkPayload(questionDetails, linkPayload);

                link.setPayload(newPayload);

                linkToQuestionDetails.put(link, questionDetails);

            } catch (Exception e) {
                log.atError()
                        .setMessage("Ошибка обработки ссылки")
                        .addKeyValue("message", e.getMessage())
                        .addKeyValue(LogKey.LINK, link)
                        .log();

                linkToQuestionDetails.put(link, null);
            }
        }

        return linkToQuestionDetails;
    }

    private boolean linkHasUpdates(StackOverflowQuestionDetails questionDetails) {
        // Обновления по ссылке есть, если после фильтрации комменты или ответы не пустые
        return !questionDetails.answers().isEmpty()
                || !questionDetails.comments().isEmpty();
    }

    private String fetchNewLinkPayload(
            StackOverflowQuestionDetails questionDetails, StackOverflowLinkPayload oldLinkPayload) {
        Long newAnswerCreationDate =
                questionAnswerService.fetchNewCreationDate(questionDetails, oldLinkPayload.answerCreationDate());
        Long newCommentCreationDate =
                questionCommentService.fetchNewCreationDate(questionDetails, oldLinkPayload.answerCreationDate());

        return serializePayloadToString(new StackOverflowLinkPayload(newAnswerCreationDate, newCommentCreationDate));
    }

    private Map<Long, StackOverflowQuestionDetails> fetchDetailQuestions(List<Link> links) {
        List<Long> ids = new ArrayList<>();
        Map<Long, StackOverflowQuestion> questionMap = new HashMap<>();
        Map<Long, List<StackOverflowQuestionAnswer>> questionAnswersMap = new HashMap<>();
        Map<Long, List<StackOverflowQuestionComment>> questionCommentsMap = new HashMap<>();

        for (Link link : links) {
            Long id = UrlParser.parseQuestionId(link.getUrl());

            ids.add(id);

            if (ids.size() % THRESHOLD == 0) {
                fetchAndCollectAll(ids, questionMap, questionAnswersMap, questionCommentsMap);
            }
        }

        fetchAndCollectAll(ids, questionMap, questionAnswersMap, questionCommentsMap);

        return aggregateDetailQuestions(questionMap, questionAnswersMap, questionCommentsMap);
    }

    private Map<Long, StackOverflowQuestionDetails> aggregateDetailQuestions(
            Map<Long, StackOverflowQuestion> questionMap,
            Map<Long, List<StackOverflowQuestionAnswer>> questionAnswersMap,
            Map<Long, List<StackOverflowQuestionComment>> questionCommentsMap) {
        Map<Long, StackOverflowQuestionDetails> detailQuestions = new HashMap<>();

        for (var idToQustion : questionMap.entrySet()) {
            detailQuestions.put(
                    idToQustion.getKey(),
                    new StackOverflowQuestionDetails(
                            idToQustion.getValue(),
                            questionAnswersMap.getOrDefault(idToQustion.getKey(), new ArrayList<>()),
                            questionCommentsMap.getOrDefault(idToQustion.getKey(), new ArrayList<>())));
        }

        return detailQuestions;
    }

    private void fetchAndCollectAll(
            List<Long> ids,
            Map<Long, StackOverflowQuestion> questionMap,
            Map<Long, List<StackOverflowQuestionAnswer>> questionAnswersMap,
            Map<Long, List<StackOverflowQuestionComment>> questionCommentsMap) {
        questionService.fetchAndCollect(ids, questionMap);
        questionAnswerService.fetchAndCollect(ids, questionAnswersMap);
        questionCommentService.fetchAndCollect(ids, questionCommentsMap);
        ids.clear();
    }

    private StackOverflowLinkPayload parseLinkPayload(Link link) {
        try {
            JsonNode node = objectMapper.readTree(link.getPayload());

            Long answerCreationDate = node.has("answerCreationDate")
                    ? node.get("answerCreationDate").asLong()
                    : 0L;

            Long commentCreationDate = node.has("commentCreationDate")
                    ? node.get("commentCreationDate").asLong()
                    : 0L;

            return new StackOverflowLinkPayload(answerCreationDate, commentCreationDate);
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Битые данные, невозможно распарсить payload для ссылки")
                    .addKeyValue(LogKey.URL, link.getUrl())
                    .addKeyValue(LogKey.PAYLOAD, link.getPayload())
                    .log();

            throw new IllegalArgumentException("Битые данные payload");
        }
    }

    @Override
    public boolean isAllowedDomain(String domain) {
        return stackoverflowProperties.getDomain().equals(domain);
    }

    @Override
    public String getDomain() {
        return stackoverflowProperties.getDomain();
    }

    @Override
    public String initializeLinkPayload(String url) {
        Long questionId = UrlParser.parseQuestionId(url);

        List<StackOverflowQuestion> questions = client.getQuestions(List.of(questionId));

        if (questions.isEmpty()) {
            log.atError()
                    .setMessage("Ошибка, инициализации ссылки, StackOverflow")
                    .log();

            throw new StackOverflowException(
                    "Ошибка, инициализации ссылки",
                    "Возможно ссылка несуществует, неверная или заблокирована",
                    HttpStatus.BAD_REQUEST.value() + "");
        }

        try {
            return serializePayloadToString(new StackOverflowLinkPayload(
                    initializeAnswerCreationDate(questionId), initializeCommentCreationDate(questionId)));
        } catch (IllegalArgumentException e) {
            throw new StackOverflowException(
                    "Не удалось серилизовать payload",
                    "Ошибка инициализации ссылки из внешнего api",
                    HttpStatus.BAD_GATEWAY.value() + "");
        }
    }

    private String serializePayloadToString(StackOverflowLinkPayload stackOverflowLinkPayload) {
        try {
            return objectMapper.writeValueAsString(stackOverflowLinkPayload);
        } catch (JsonProcessingException e) {
            log.atError()
                    .setMessage("Не удалось сериализовать payload")
                    .addKeyValue(LogKey.PAYLOAD, stackOverflowLinkPayload)
                    .log();

            throw new IllegalArgumentException("Не удалось сериализовать данные");
        }
    }

    private Long initializeAnswerCreationDate(Long questionId) {
        List<StackOverflowQuestionAnswer> answers = client.getQuestionAnswers(List.of(questionId));

        if (answers.isEmpty()) {
            return 0L;
        }

        return answers.getFirst().creationDate();
    }

    private Long initializeCommentCreationDate(Long questionId) {
        List<StackOverflowQuestionComment> comments = client.getQuestionComments(List.of(questionId));

        if (comments.isEmpty()) {
            return 0L;
        }

        return comments.getFirst().creationDate();
    }
}
