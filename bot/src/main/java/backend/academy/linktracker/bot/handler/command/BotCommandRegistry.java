package backend.academy.linktracker.bot.handler.command;

import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.exception.AppException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class BotCommandRegistry {
    private Map<String, CommandProcessor> processors;

    public BotCommandRegistry(List<CommandProcessor> commandProcessors) {
        processors = new HashMap<>();

        for (CommandProcessor processor : commandProcessors) {
            processors.put(processor.getCommand(), processor);
        }
    }

    public CommandProcessor getProcessorByCommand(String command) {
        if (!processors.containsKey(command)) {
            log.atWarn()
                    .setMessage("Обработчик команды не найден")
                    .addKeyValue(LogKey.COMMAND, command)
                    .log();

            throw new AppException("Нет нужного обработчика команды");
        }

        return processors.get(command);
    }
}
