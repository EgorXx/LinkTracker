package backend.academy.linktracker.bot.statemachine.result.handler.impl;

import backend.academy.linktracker.bot.dto.BotResponse;
import backend.academy.linktracker.bot.service.BotService;
import backend.academy.linktracker.bot.statemachine.result.handler.StateResultHandler;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Order(2)
public class BotActionStateResultHandler implements StateResultHandler {
    private final BotService botService;

    @Override
    public void handle(BotResponse result, Long chatId) {
        if (result.action() == null) return;

        Map<String, String> data = result.data();

        switch (result.action()) {
            case TRACK_LINK -> botService.addTrackLink(chatId, data.get("url"), data.get("tags"));
            case UNTRACK_LINK -> botService.untrackLink(chatId, data.get("url"));
            case FIND_ALL_TRACK_LINKS -> botService.getAllTrackLinks(chatId, data.get("tag"));
            case null -> throw new RuntimeException("Пришел null для действия бота");
        }
    }
}
