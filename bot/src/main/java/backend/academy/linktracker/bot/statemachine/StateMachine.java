package backend.academy.linktracker.bot.statemachine;

import backend.academy.linktracker.bot.dto.BotResponse;
import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.statemachine.entity.StateType;
import backend.academy.linktracker.bot.statemachine.result.StateResult;
import backend.academy.linktracker.bot.statemachine.session.UserSession;
import backend.academy.linktracker.bot.statemachine.session.UserSessionStorage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class StateMachine {
    private final UserSessionStorage userSessionStorage;
    private final Map<StateType, State> type2Impl;
    private final MessageService messageService;

    public StateMachine(UserSessionStorage userSessionStorage, List<State> states, MessageService messageService) {
        this.userSessionStorage = userSessionStorage;
        this.type2Impl = new HashMap<>();
        this.messageService = messageService;

        for (State state : states) {
            type2Impl.put(state.getStateType(), state);
        }
    }

    public void setState(Long chatId, StateType stateType) {
        State state = type2Impl.get(stateType);

        UserSession userSession = userSessionStorage
                .getSessionByChatId(chatId)
                .orElseGet(() -> new UserSession(chatId, state, new HashMap<>()));

        userSession.setState(state);

        userSessionStorage.saveSession(userSession);

        log.atDebug()
                .setMessage("Для сессии установлено новое состояние, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.STATE, stateType)
                .log();
    }

    public void clearSession(Long chatId) {
        userSessionStorage.deleteSession(chatId);
    }

    public void addDataToSession(Long chatId, String key, String value) {
        UserSession userSession = userSessionStorage.getSessionByChatId(chatId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Невозможно обновить данные сессии, сессия отсутствует, ")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            throw new RuntimeException("Сессия отсутсвует");
        });

        userSession.getData().put(key, value);
        userSessionStorage.saveSession(userSession);

        log.atDebug()
                .setMessage("Для сессии добавлены новые данные, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.DATA_KEY, key)
                .addKeyValue(LogKey.DATA_VALUE, value)
                .log();
    }

    public BotResponse handleMessage(Long chatId, String message) {
        UserSession userSession = userSessionStorage.getSessionByChatId(chatId).orElse(null);

        if (userSession == null) {
            log.atDebug()
                    .setMessage("Ссесия отсутствует, ")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            return new BotResponse(messageService.get(MessageKey.COMMAND_UNKNOWN), null, null, null);
        }

        State state = userSession.getState();

        StateResult stateResult = state.handleMessage(chatId, message);

        StateType nexType = stateResult.getNextState();
        if (nexType != null && nexType != StateType.CLEAR) {
            setState(chatId, nexType);
        }

        Map<String, String> newData = stateResult.getNewData();
        if (newData != null) {
            for (var entry : newData.entrySet()) {
                addDataToSession(chatId, entry.getKey(), entry.getValue());
            }
        }

        if (nexType == StateType.CLEAR) {
            clearSession(chatId);
        }

        return new BotResponse(
                stateResult.getAnswer(), stateResult.getAction(), userSession.getData(), stateResult.getReplyButtons());
    }
}
