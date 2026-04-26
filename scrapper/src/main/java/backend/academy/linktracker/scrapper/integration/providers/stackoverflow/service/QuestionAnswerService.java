package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.service;

import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionAnswer;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionDetails;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.exception.StackOverflowException;
import backend.academy.linktracker.scrapper.logging.LogKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionAnswerService implements DescriptionBuilder {
    private final StackOverflowClient stackOverflowClient;

    private static final int PREVIEW_LENGTH = 200;

    public void fetchAndCollect(List<Long> ids, Map<Long, List<StackOverflowQuestionAnswer>> map) {
        if (ids.isEmpty()) return;

        try {
            List<StackOverflowQuestionAnswer> answers = stackOverflowClient.getQuestionAnswers(ids);

            for (StackOverflowQuestionAnswer answer : answers) {
                map.computeIfAbsent(answer.questionId(), k -> new ArrayList<>()).add(answer);
            }

        } catch (StackOverflowException e) {
            log.atWarn()
                    .setMessage("Не удалось проверить ссылку")
                    .addKeyValue(LogKey.EXCEPTION, e.getClass().getSimpleName())
                    .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                    .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                    .addKeyValue(LogKey.HTTP_STATUS, e.getCode())
                    .log();
        }
    }

    public void filterUpdate(List<StackOverflowQuestionAnswer> answers, Long lastAnswerCreationDate) {
        answers.removeIf(a -> a.creationDate() <= lastAnswerCreationDate);
    }

    public Long fetchNewCreationDate(StackOverflowQuestionDetails questionDetails, Long oldCreationDate) {
        return questionDetails.answers().stream()
                .mapToLong(StackOverflowQuestionAnswer::creationDate)
                .max()
                .orElse(oldCreationDate);
    }

    @Override
    public List<String> buildDescriptions(StackOverflowQuestionDetails questionDetails) {
        return questionDetails.answers().stream()
                .map(a -> buildDescription(questionDetails.question(), a))
                .toList();
    }

    private String buildDescription(StackOverflowQuestion question, StackOverflowQuestionAnswer answer) {
        String questionTitle = safe(question.title());
        String questionOwnerName = safe(question.owner().name());
        String answerOwnerName = safe(answer.owner().name());
        String creationDate = formatUnixTimestamp(answer.creationDate());
        String answerPreview = buildPreview(answer.bodyMarkdown(), PREVIEW_LENGTH);

        return """
            Обновление по вопросу%n%n\
            Тема вопроса: %s%n\
            Владелец вопроса: %s%n%n\
            Новый ответ:%n\
            Автор ответа: %s%n\
            Дата создания: %s%n\
            Превью ответа: %s%n\
            """.formatted(questionTitle, questionOwnerName, answerOwnerName, creationDate, answerPreview);
    }
}
