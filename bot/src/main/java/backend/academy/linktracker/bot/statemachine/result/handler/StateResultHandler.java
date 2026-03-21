package backend.academy.linktracker.bot.statemachine.result.handler;

import backend.academy.linktracker.bot.dto.BotResponse;

public interface StateResultHandler {
    void handle(BotResponse result, Long chatId);
}
