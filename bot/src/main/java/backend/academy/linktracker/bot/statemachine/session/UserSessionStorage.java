package backend.academy.linktracker.bot.statemachine.session;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class UserSessionStorage {
    private Map<Long, UserSession> sessions;

    public UserSessionStorage() {
        this.sessions = new HashMap<>();
    }

    public Optional<UserSession> getSessionByChatId(Long chatId) {
        return Optional.ofNullable(sessions.get(chatId));
    }

    public void saveSession(UserSession session) {
        sessions.put(session.getChatId(), session);
    }

    public void deleteSession(Long chatId) {
        sessions.remove(chatId);
    }
}
