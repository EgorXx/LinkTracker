package backend.academy.linktracker.bot.handler.impl;

import backend.academy.linktracker.bot.entity.Command;
import backend.academy.linktracker.bot.handler.CommandProcessor;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import backend.academy.linktracker.bot.util.MessageUtil;
import com.pengrad.telegrambot.model.Message;
import org.springframework.stereotype.Component;

@Component
public class HelpCommandProcessor implements CommandProcessor {
    private final TelegramSender telegramSender;

    public HelpCommandProcessor(TelegramSender telegramSender) {
        this.telegramSender = telegramSender;
    }

    @Override
    public void process(Message message) {
        Long chatId = TelegramBotUtil.getChatId(message);

        String responseText = MessageUtil.getMessageHelpCommand();

        telegramSender.sendMessage(chatId, responseText);
    }

    @Override
    public Command getTypeCommand() {
        return Command.HELP;
    }
}
