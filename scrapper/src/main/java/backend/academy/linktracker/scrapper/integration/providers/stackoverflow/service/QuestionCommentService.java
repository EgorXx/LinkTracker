package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.service;

import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.PostType;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionComment;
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
public class QuestionCommentService implements DescriptionBuilder {
    private final StackOverflowClient stackOverflowClient;

    private static final int PREVIEW_LENGTH = 200;

    public void fetchAndCollect(List<Long> ids, Map<Long, List<StackOverflowQuestionComment>> map) {
        if (ids.isEmpty()) return;

        try {
            List<StackOverflowQuestionComment> comments = stackOverflowClient.getQuestionComments(ids);

            for (StackOverflowQuestionComment comment : comments) {
                if (comment.postType() == PostType.QUESTION) {
                    Long questionId = comment.postId();

                    map.computeIfAbsent(questionId, k -> new ArrayList<>()).add(comment);
                }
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

    public void filterUpdate(List<StackOverflowQuestionComment> comments, Long commentCreationDate) {
        comments.removeIf(c -> c.creationDate() <= commentCreationDate);
    }

    public Long fetchNewCreationDate(StackOverflowQuestionDetails questionDetails, Long oldCreationDate) {
        return questionDetails.comments().stream()
                .mapToLong(StackOverflowQuestionComment::creationDate)
                .max()
                .orElse(oldCreationDate);
    }

    @Override
    public List<String> buildDescriptions(StackOverflowQuestionDetails questionDetails) {
        return questionDetails.comments().stream()
                .map(c -> buildDescription(questionDetails.question(), c))
                .toList();
    }

    private String buildDescription(StackOverflowQuestion question, StackOverflowQuestionComment comment) {
        String questionTitle = safe(question.title());
        String questionOwnerName = safe(question.owner().name());
        String commentOwnerName = safe(comment.owner().name());
        String creationDate = formatUnixTimestamp(comment.creationDate());
        String commentPreview = buildPreview(comment.bodyMarkdown(), PREVIEW_LENGTH);

        return """
            Обновление по вопросу%n%n\
            Тема вопроса: %s%n\
            Владелец вопроса: %s%n%n\
            Новый комментарий:%n\
            Автор комментария: %s%n\
            Дата создания: %s%n\
            Превью комментария: %s%n\
            """.formatted(questionTitle, questionOwnerName, commentOwnerName, creationDate, commentPreview);
    }
}
