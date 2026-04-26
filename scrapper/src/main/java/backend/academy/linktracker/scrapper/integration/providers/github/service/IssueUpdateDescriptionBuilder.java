package backend.academy.linktracker.scrapper.integration.providers.github.service;

import backend.academy.linktracker.scrapper.integration.providers.github.entity.GitHubIssue;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class IssueUpdateDescriptionBuilder {
    private static final int PREVIEW_LIMIT = 200;
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("UTC"));

    private static final String FAILURE_CHECK_UPDATE = """
        Не удалось проверить ссылку на наличие обновлений, возможно с ней что-то не так :(
        """;

    public List<String> buildDescriptions(List<GitHubIssue> gitHubIssues) {
        // Если null - значит ссылку проверить не удалось
        if (gitHubIssues == null) {
            return new ArrayList<>(List.of(FAILURE_CHECK_UPDATE));
        }

        return gitHubIssues.stream().map(this::buildDescription).toList();
    }

    private String buildDescription(GitHubIssue issue) {
        if (issue == null) {
            return FAILURE_CHECK_UPDATE;
        }

        String type = isPullRequest(issue) ? "PR" : "Issue";
        String title = safeValue(issue.title(), "<no title>");
        String author = issue.user() != null ? safeValue(issue.user().login(), "<unknown user>") : "<unknown user>";
        String createdAt = formatCreatedAt(issue.createdAt());
        String bodyPreview = buildBodyPreview(issue.body());

        return "%s update%nTitle: %s%nAuthor: %s%nCreated at: %s%nPreview: %s%n"
                .formatted(type, title, author, createdAt, bodyPreview);
    }

    private static boolean isPullRequest(GitHubIssue issue) {
        return issue.pullRequest() != null
                && issue.pullRequest().url() != null
                && !issue.pullRequest().url().isBlank();
    }

    private static String formatCreatedAt(Instant createdAt) {
        return createdAt != null ? DATE_TIME_FORMATTER.format(createdAt) : "<unknown creation time>";
    }

    private static String buildBodyPreview(String body) {
        if (body == null || body.isBlank()) {
            return "<empty body>";
        }

        String normalized = body.replaceAll("\\s+", " ").trim();

        if (normalized.length() <= PREVIEW_LIMIT) {
            return normalized;
        }

        return normalized.substring(0, PREVIEW_LIMIT) + "...";
    }

    private static String safeValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
