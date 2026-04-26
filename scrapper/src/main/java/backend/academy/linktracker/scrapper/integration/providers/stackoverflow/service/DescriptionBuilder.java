package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.service;

import backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity.StackOverflowQuestionDetails;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public interface DescriptionBuilder {
    DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm").withZone(ZoneId.systemDefault());

    List<String> buildDescriptions(StackOverflowQuestionDetails questionDetails);

    default String safe(String value) {
        return value == null ? "" : value;
    }

    default String formatUnixTimestamp(long unixTimestamp) {
        return FORMATTER.format(Instant.ofEpochSecond(unixTimestamp));
    }

    default String buildPreview(String bodyMarkdown, int maxLength) {
        if (bodyMarkdown == null || bodyMarkdown.isBlank()) {
            return "";
        }

        String normalized = bodyMarkdown.replace("\r", "").replace("\n", " ").trim();

        if (normalized.length() <= maxLength) {
            return normalized;
        }

        return normalized.substring(0, maxLength) + "...";
    }
}
