package backend.academy.linktracker.bot.handler.command;

import backend.academy.linktracker.bot.entity.Command;
import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.StateMachine;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.properties.BotConfig;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommandHandler {
    private final TelegramSender telegramSender;
    private final BotCommandRegistry commandRegistry;
    private final BotConfig botConfig;
    private final StateMachine stateMachine;
    private final MessageService messageService;

    public void handle(Message message) {
        Long chatId = TelegramBotUtil.getChatId(message);
        String commandName = message.text();

        if (!isAvailableCommand(commandName)) {
            telegramSender.sendMessage(chatId, messageService.get(MessageKey.COMMAND_UNKNOWN));
            return;
        }

        stateMachine.clearSession(chatId);

        CommandProcessor commandProcessor = commandRegistry.getProcessorByCommand(commandName);
        commandProcessor.process(message);
    }

    private boolean isAvailableCommand(String commandName) {
        for (Command command : botConfig.getCommands()) {
            if (command.getName().equals(commandName)) {
                return true;
            }
        }

        return false;
    }
}
