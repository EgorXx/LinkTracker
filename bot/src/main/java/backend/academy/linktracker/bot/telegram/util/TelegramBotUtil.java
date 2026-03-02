package backend.academy.linktracker.bot.telegram.util;

import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import lombok.experimental.UtilityClass;

@UtilityClass
public class TelegramBotUtil {
    public Long getChatId(Update update) {
        if (update.message() != null) {
            return update.message().chat().id();
        }

        return 1L;
    }

    public Long getUserId(Update update) {
        if (update.message() != null) {
            return update.message().from().id();
        }

        return 1L;
    }

    public Long getChatId(Message message) {
        if (message != null) {
            return message.chat().id();
        }

        return 1L;
    }

    public Long getUserId(Message message) {
        if (message != null) {
            return message.from().id();
        }

        return 1L;
    }
}
