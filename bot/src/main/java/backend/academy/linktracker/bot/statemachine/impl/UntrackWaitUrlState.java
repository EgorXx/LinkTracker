package backend.academy.linktracker.bot.statemachine.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.State;
import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import backend.academy.linktracker.bot.util.LinkValidator;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UntrackWaitUrlState implements State {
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
                .answer(messageService.get(MessageKey.COMMAND_UNTRACK_END))
                .action(BotActionType.UNTRACK_LINK)
                .nextState(StateType.CLEAR)
                .newData(Map.of("url", message))
                .build();
    }

    @Override
    public StateType getStateType() {
        return StateType.UNTRACK_WAIT_URL_STATE;
    }
}
