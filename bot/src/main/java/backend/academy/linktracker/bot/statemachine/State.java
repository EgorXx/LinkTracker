package backend.academy.linktracker.bot.statemachine;

import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;

public interface State {
    StateResult handleMessage(Long chatId, String message);

    StateType getStateType();
}
