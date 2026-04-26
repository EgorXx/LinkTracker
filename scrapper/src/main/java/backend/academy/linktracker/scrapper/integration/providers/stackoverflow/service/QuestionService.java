package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.service;

import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.client.StackOverflowClient;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestion;
import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.exception.StackOverflowException;
import backend.academy.linktracker.scrapper.logging.LogKey;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionService {
    private final StackOverflowClient stackOverflowClient;

    public void fetchAndCollect(List<Long> ids, Map<Long, StackOverflowQuestion> map) {
        if (ids.isEmpty()) return;

        try {
            stackOverflowClient.getQuestions(ids).forEach(q -> map.put(q.questionId(), q));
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
}
