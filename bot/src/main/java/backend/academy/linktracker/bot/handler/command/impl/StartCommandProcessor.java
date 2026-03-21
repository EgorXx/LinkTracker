package backend.academy.linktracker.bot.handler.command.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.handler.command.CommandProcessor;
import backend.academy.linktracker.bot.service.BotService;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StartCommandProcessor implements CommandProcessor {
    private final TelegramSender telegramSender;
    private final BotService botService;
    private final MessageService messageService;

    @Override
    public void process(Message message) {
        Long chatId = TelegramBotUtil.getChatId(message);

        botService.registerChat(chatId);

        telegramSender.sendMessage(chatId, messageService.get(MessageKey.COMMAND_START));
    }

    @Override
    public String getCommand() {
        return "/start";
    }
}
