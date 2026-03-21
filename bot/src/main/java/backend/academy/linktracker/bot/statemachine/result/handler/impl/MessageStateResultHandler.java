package backend.academy.linktracker.bot.statemachine.result.handler.impl;

import backend.academy.linktracker.bot.dto.BotResponse;
import backend.academy.linktracker.bot.statemachine.result.handler.StateResultHandler;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Order(1)
public class MessageStateResultHandler implements StateResultHandler {
    private final TelegramSender telegramSender;

    @Override
    public void handle(BotResponse result, Long chatId) {
        if (result.answer() != null && result.replyButtons() != null) {
            telegramSender.sendMessageWithReplyKeyboard(chatId, result.answer(), result.replyButtons());
            return;
        }

        if (result.answer() != null) {
            telegramSender.sendMessage(chatId, result.answer());
        }
    }
}
