package backend.academy.linktracker.bot.util;

import backend.academy.linktracker.bot.telegram.properties.BotConfig;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class LinkValidator {

    private final List<Pattern> allowedPatterns;

    public LinkValidator(BotConfig botConfig) {
        this.allowedPatterns = botConfig.getAllowedLinkPatterns().stream()
                .map(Pattern::compile)
                .toList();
    }

    public boolean isAllowed(String url) {
        return allowedPatterns.stream().anyMatch(pattern -> pattern.matcher(url).matches());
    }
}
