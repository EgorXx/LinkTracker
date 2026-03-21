package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.dto.BotResponse;
import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.StateMachine;
import backend.academy.linktracker.bot.statemachine.result.handler.StateResultHandler;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import com.pengrad.telegrambot.model.Message;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageHandler {
    private final StateMachine stateMachine;
    private final TelegramSender telegramSender;
    private final List<StateResultHandler> stateResultHandlers;
    private final MessageService messageService;

    public void handle(Message message) {
        Long chatId = TelegramBotUtil.getChatId(message);

        String text = message.text();

        if (text == null) {
            telegramSender.sendMessage(chatId, messageService.get(MessageKey.COMMAND_UNKNOWN));
            return;
        }

        BotResponse botResponse = stateMachine.handleMessage(chatId, text);
        stateResultHandlers.forEach(h -> h.handle(botResponse, chatId));
    }
}
