package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.entity.Command;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import backend.academy.linktracker.bot.util.MessageUtil;
import com.pengrad.telegrambot.model.Message;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CommandHandler {
    private final Map<Command, CommandProcessor> processors;
    private final TelegramSender telegramSender;

    public CommandHandler(TelegramSender telegramSender, List<CommandProcessor> commandProcessors) {
        this.telegramSender = telegramSender;

        this.processors = new HashMap<>();

        for (CommandProcessor commandProcessor : commandProcessors) {
            processors.put(commandProcessor.getTypeCommand(), commandProcessor);
        }
    }

    public void handle(Message message) {
        Command command = Command.fromString(message.text());

        if (command == null) {
            long chatId = TelegramBotUtil.getChatId(message);
            telegramSender.sendMessage(chatId, MessageUtil.getMessageUnknownCommand());
            return;
        }

        CommandProcessor commandProcessor = processors.get(command);
        commandProcessor.process(message);
    }
}
