package backend.academy.linktracker.bot.statemachine.result;

import backend.academy.linktracker.bot.statemachine.entity.BotActionType;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import java.util.List;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
@Builder
public class StateResult {
    private String answer;
    private BotActionType action;
    private List<String> replyButtons;
    private StateType nextState;
    private Map<String, String> newData;
}
