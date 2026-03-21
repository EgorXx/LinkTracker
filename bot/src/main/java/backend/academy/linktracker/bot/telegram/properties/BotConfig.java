package backend.academy.linktracker.bot.telegram.properties;

import backend.academy.linktracker.bot.entity.Command;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@ConfigurationProperties(prefix = "bot")
@Component
@Setter
@Getter
public class BotConfig {
    private List<Command> commands;
    private List<String> allowedLinkPatterns;
}
