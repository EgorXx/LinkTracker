package backend.academy.linktracker.bot.statemachine.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.State;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import backend.academy.linktracker.bot.util.LinkValidator;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TrackWaitUrlState implements State {
    private final LinkValidator linkValidator;
    private final MessageService messageService;

    @Override
    public StateResult handleMessage(Long chatId, String message) {
        if (!linkValidator.isAllowed(message)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_WRONG_URL_FORMAT))
                    .build();
        }

        return StateResult.builder()
                .answer(messageService.get(MessageKey.COMMAND_TRACK_SUGGESTION_TAGS))
                .replyButtons(List.of("да", "нет"))
                .nextState(StateType.WAIT_CONFIRMATION_URL_TAGS_STATE)
                .newData(Map.of("url", message))
                .build();
    }

    @Override
    public StateType getStateType() {
        return StateType.TRACK_WAIT_URL_STATE;
    }
}
