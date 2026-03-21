package backend.academy.linktracker.bot.statemachine.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.State;
import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaitConfirmationTagSearchLinksState implements State {
    private final MessageService messageService;

    @Override
    public StateResult handleMessage(Long chatId, String message) {
        if ("да".equalsIgnoreCase(message)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_LIST_INPUT_TAG))
                    .nextState(StateType.WAIT_TAG_SEARCH_LINKS)
                    .build();
        }

        if ("нет".equalsIgnoreCase(message)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_LIST_END))
                    .nextState(StateType.CLEAR)
                    .action(BotActionType.FIND_ALL_TRACK_LINKS)
                    .build();
        }

        return StateResult.builder()
                .answer(messageService.get(MessageKey.COMMAND_WRONG_SUGGESTION_TAGS_FORMAT))
                .replyButtons(List.of("да", "нет"))
                .build();
    }

    @Override
    public StateType getStateType() {
        return StateType.WAIT_CONFIRMATION_TAG_SEARCH_LINKS;
    }
}
