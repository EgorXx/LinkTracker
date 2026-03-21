package backend.academy.linktracker.bot.handler.command.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.handler.command.CommandProcessor;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.StateMachine;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import com.pengrad.telegrambot.model.Message;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ListCommandProcessor implements CommandProcessor {
    private final TelegramSender telegramSender;
    private final StateMachine stateMachine;
    private final MessageService messageService;

    @Override
    public void process(Message message) {
        Long chatId = TelegramBotUtil.getChatId(message);

        telegramSender.sendMessageWithReplyKeyboard(
                chatId, messageService.get(MessageKey.COMMAND_LIST_START), List.of("да", "нет"));

        stateMachine.setState(chatId, StateType.WAIT_CONFIRMATION_TAG_SEARCH_LINKS);
    }

    @Override
    public String getCommand() {
        return "/list";
    }
}
