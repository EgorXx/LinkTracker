package backend.academy.linktracker.bot.statemachine.impl;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.State;
import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import java.util.Map;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WaitTagSearchLinksState implements State {
    private final MessageService messageService;

    private static final Pattern TAG_PATTERN = Pattern.compile("^[a-zA-Zа-яА-ЯёЁ]+$");

    @Override
    public StateResult handleMessage(Long chatId, String message) {
        if (!isValidTags(message)) {
            return StateResult.builder()
                    .answer(messageService.get(MessageKey.COMMAND_LIST_WRONG_FORMAT_INPUT_TAG))
                    .build();
        }

        return StateResult.builder()
                .answer(messageService.get(MessageKey.COMMAND_LIST_END))
                .newData(Map.of("tag", message))
                .action(BotActionType.FIND_ALL_TRACK_LINKS)
                .nextState(StateType.CLEAR)
                .build();
    }

    @Override
    public StateType getStateType() {
        return StateType.WAIT_TAG_SEARCH_LINKS;
    }

    public boolean isValidTags(String input) {
        return TAG_PATTERN.matcher(input.trim()).matches();
    }
}
