package backend.academy.linktracker.bot.statemachine.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.State;
import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaitConfirmationUrlTagsState implements State {
    private final MessageService messageService;

    @Override
    public StateResult handleMessage(Long chatId, String message) {
        String text = message.toLowerCase(Locale.ROOT);

        if ("да".equalsIgnoreCase(text)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_TRACK_INPUT_TAGS))
                    .nextState(StateType.WAIT_URL_TAGS_STATE)
                    .build();
        }

        if ("нет".equalsIgnoreCase(text)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_TRACK_END))
                    .action(BotActionType.TRACK_LINK)
                    .nextState(StateType.CLEAR)
                    .build();
        }

        return StateResult.builder()
                .answer(messageService.get(MessageKey.COMMAND_WRONG_SUGGESTION_TAGS_FORMAT))
                .replyButtons(List.of("да", "нет"))
                .build();
    }

    @Override
    public StateType getStateType() {
        return StateType.WAIT_CONFIRMATION_URL_TAGS_STATE;
    }
}
