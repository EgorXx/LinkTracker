package backend.academy.linktracker.bot.statemachine.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.State;
import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaitUrlTagsState implements State {
    private final MessageService messageService;

    @Override
    public StateResult handleMessage(Long chatId, String message) {
        if (!isValidTags(message)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_TRACK_WRONG_INPUT_TAGS_FORMAT))
                    .build();
        }

        return StateResult.builder()
                .answer(messageService.get(MessageKey.COMMAND_TRACK_END))
                .action(BotActionType.TRACK_LINK)
                .nextState(StateType.CLEAR)
                .newData(Map.of("tags", message))
                .build();
    }

    public boolean isValidTags(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }

        String[] tags = input.split(",");
        for (String tag : tags) {
            if (!tag.trim().matches("^[\\w\\p{L}]+$")) {
                return false;
            }
        }
        return true;
    }

    @Override
    public StateType getStateType() {
        return StateType.WAIT_URL_TAGS_STATE;
    }
}
