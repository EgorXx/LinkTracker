package backend.academy.linktracker.bot.handler.impl;

import backend.academy.linktracker.bot.entity.Command;
import backend.academy.linktracker.bot.handler.CommandProcessor;
import backend.academy.linktracker.bot.service.UserService;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import backend.academy.linktracker.bot.util.MessageUtil;
import com.pengrad.telegrambot.model.Message;
import org.springframework.stereotype.Component;

@Component
public class StartCommandProcessor implements CommandProcessor {

    private final TelegramSender telegramSender;

    private final UserService userService;

    public StartCommandProcessor(TelegramSender telegramSender, UserService userService) {
        this.telegramSender = telegramSender;
        this.userService = userService;
    }

    @Override
    public void process(Message message) {
        Long userId = TelegramBotUtil.getUserId(message);
        Long chatId = TelegramBotUtil.getChatId(message);

        userService.registerUser(userId, chatId);

        String responseText = MessageUtil.getMessageStartCommand();

        telegramSender.sendMessage(chatId, responseText);
    }

    @Override
    public Command getTypeCommand() {
        return Command.START;
    }
}
