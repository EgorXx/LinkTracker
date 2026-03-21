package backend.academy.linktracker.bot.runner;

import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.telegram.properties.BotConfig;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SetMyCommands;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SetBotCommandsRunner implements ApplicationRunner {
    private final TelegramBot telegramBot;
    private final BotConfig botConfig;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        BotCommand[] botCommands = botConfig.getCommands().stream()
                .map(c -> new BotCommand(c.getName(), c.getDescription()))
                .toArray(BotCommand[]::new);

        log.atInfo()
                .setMessage("Инициализация команд,")
                .addKeyValue(
                        LogKey.COMMANDS,
                        Arrays.stream(botCommands).map(String::valueOf).collect(Collectors.joining(", ")))
                .log();

        SetMyCommands request = new SetMyCommands(botCommands);
        request.scope(new BotCommandScopeDefault());

        telegramBot.execute(request);
    }
}
