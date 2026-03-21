package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.entity.Command;
import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.telegram.properties.BotConfig;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {
    private final MessageSource messageSource;
    private final BotConfig botConfig;

    private String helpMessage;

    @PostConstruct
    public void initHelpMessage() {
        StringBuilder sb = new StringBuilder();
        sb.append("Список доступных команд:\n");

        for (Command c : botConfig.getCommands()) {
            sb.append("\t");
            sb.append(c.getName());
            sb.append(" - ");
            sb.append(c.getDescription());
            sb.append("\n");
        }

        helpMessage = sb.toString();
    }

    public String get(MessageKey messageKey, Object... args) {
        return messageSource.getMessage(messageKey.getKey(), args, Locale.getDefault());
    }

    public String buildHelpMessage() {
        return helpMessage;
    }

    public String buildSaveLinkMessage(String url, List<String> tags) {
        if (tags.isEmpty()) {
            return messageSource.getMessage(
                    MessageKey.LINK_SUCCESSFUL_SAVE_WITHOUT_TAG.getKey(), new Object[] {url}, Locale.getDefault());
        }

        return messageSource.getMessage(
                MessageKey.LINK_SUCCESSFUL_SAVE_WITH_TAG.getKey(),
                new Object[] {url, String.join(" ", tags)},
                Locale.getDefault());
    }

    public String buildDeleteLinkMessage(String url, List<String> tags) {
        if (tags.isEmpty()) {
            return messageSource.getMessage(
                    MessageKey.LINK_SUCCESSFUL_DELETE_WITHOUT_TAG.getKey(), new Object[] {url}, Locale.getDefault());
        }

        return messageSource.getMessage(
                MessageKey.LINK_SUCCESSFUL_DELETE_WITH_TAG.getKey(),
                new Object[] {url, String.join(" ", tags)},
                Locale.getDefault());
    }

    public String buildUpdateUrlMessage(String url, String description) {
        return String.format("Пришло обновление!%n%nCсылка: %s%n%nОписание обновления: %s", url, description);
    }

    public String buildGetTrackLinksByTagMessage(List<String> urls, String tag) {
        StringBuilder sb = new StringBuilder();

        if (urls.isEmpty()) {
            sb.append("Отслеживаемые ссылки (c тегом - \"%s\") отсутствуют.".formatted(tag));
            return sb.toString();
        }

        sb.append("Отслеживаемые ссылки (c тегом - \"%s\") успешно получены!%n%n".formatted(tag));

        for (String url : urls) {
            sb.append("\t- ");
            sb.append(url);
            sb.append("\n");
        }

        return sb.toString();
    }

    public String buildGetTrackLinksMessage(List<String> urls) {
        StringBuilder sb = new StringBuilder();

        if (urls.isEmpty()) {
            sb.append("Отслеживаемые ссылки отсутствуют.");
            return sb.toString();
        }

        sb.append("Отслеживаемые ссылки успешно получены!\n\n");

        for (String url : urls) {
            sb.append("\t- ");
            sb.append(url);
            sb.append("\n");
        }

        return sb.toString();
    }
}
