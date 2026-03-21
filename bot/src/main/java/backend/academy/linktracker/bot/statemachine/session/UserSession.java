package backend.academy.linktracker.bot.statemachine.session;

import backend.academy.linktracker.bot.statemachine.State;
import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
@ToString
public class UserSession {
    private Long chatId;
    private State state;
    private Map<String, String> data;
}
