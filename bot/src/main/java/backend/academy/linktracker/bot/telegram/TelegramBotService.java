package backend.academy.linktracker.bot.telegram;

import backend.academy.linktracker.bot.entity.Command;
import backend.academy.linktracker.bot.handler.DispatcherHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.BotCommand;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.model.botcommandscope.BotCommandScopeDefault;
import com.pengrad.telegrambot.request.SetMyCommands;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class TelegramBotService {

    private final TelegramBot telegramBot;
    private final DispatcherHandler dispatcherHandler;

    public TelegramBotService(TelegramBot telegramBot, DispatcherHandler dispatcherHandler) {
        this.telegramBot = telegramBot;
        this.dispatcherHandler = dispatcherHandler;
    }

    @PostConstruct
    public void init() {
        log.atInfo().setMessage("Инициализация слушателя обновлений").log();

        telegramBot.setUpdatesListener(list -> {
            for (Update update : list) {
                dispatcherHandler.handleUpdate(update);
            }

            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });

        setCommands();
    }

    private void setCommands() {
        BotCommand[] botCommands = new BotCommand[Command.values().length];

        for (int i = 0; i < Command.values().length; i++) {
            String commandName = Command.values()[i].getName().replace("/", "");
            String commandDescription = Command.values()[i].getDescription();
            botCommands[i] = new BotCommand(commandName, commandDescription);
        }

        log.atDebug()
                .setMessage("Инициализация команд,")
                .addKeyValue(
                        "список команд",
                        Arrays.stream(botCommands).map(String::valueOf).collect(Collectors.joining(", ")))
                .log();

        SetMyCommands request = new SetMyCommands(botCommands);
        request.scope(new BotCommandScopeDefault());

        telegramBot.execute(request);
    }
}
