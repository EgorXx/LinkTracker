package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.service;

import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionDetails;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class QuestionUpdateDescriptionBuilder {
    private final List<DescriptionBuilder> descriptionBuilders;

    private static final String FAILURE_CHECK_UPDATE = """
        Не удалось проверить ссылку на наличие обновлений, возможно с ней что-то не так :(
        """;

    public List<String> buildDescriptions(StackOverflowQuestionDetails questionDetails) {
        log.atDebug()
                .setMessage("Начинается анализ questionDetails и создание описаний обновлений")
                .log();

        List<String> descriptions = new ArrayList<>();

        // Если null - значит ссылку проверить не удалось
        if (questionDetails == null) {
            descriptions.add(FAILURE_CHECK_UPDATE);
            return descriptions;
        }

        for (DescriptionBuilder descriptionBuilder : descriptionBuilders) {
            descriptions.addAll(descriptionBuilder.buildDescriptions(questionDetails));
        }

        log.atDebug().setMessage("Анализ questionDetails завершен").log();

        return descriptions;
    }
}
