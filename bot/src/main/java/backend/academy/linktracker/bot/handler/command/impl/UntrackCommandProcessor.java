package backend.academy.linktracker.bot.handler.command.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.handler.command.CommandProcessor;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.StateMachine;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import com.pengrad.telegrambot.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UntrackCommandProcessor implements CommandProcessor {
    private final StateMachine stateMachine;
    private final TelegramSender telegramSender;
    private final MessageService messageService;

    @Override
    public void process(Message message) {
        Long chatId = TelegramBotUtil.getChatId(message);

        telegramSender.sendMessage(chatId, messageService.get(MessageKey.COMMAND_UNTRACK_START));
        stateMachine.setState(chatId, StateType.UNTRACK_WAIT_URL_STATE);
    }

    @Override
    public String getCommand() {
        return "/untrack";
    }
}
