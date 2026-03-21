package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.handler.command.CommandHandler;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class DispatcherHandler {
    private final CommandHandler commandHandler;
    private final MessageHandler messageHandler;

    public void handleUpdate(Update update) {
        Long chatId = TelegramBotUtil.getChatId(update);

        if (update.message() != null) {
            Message message = update.message();

            if (isCommand(message)) {
                log.atDebug()
                        .setMessage("Пришла команда от пользователя,")
                        .addKeyValue(LogKey.COMMAND, message.text())
                        .addKeyValue(LogKey.CHAT_ID, chatId)
                        .log();

                commandHandler.handle(message);
            } else {
                log.atDebug()
                        .setMessage("Пришло обычное сообщение")
                        .addKeyValue(LogKey.MESSAGE, message.text())
                        .addKeyValue(LogKey.CHAT_ID, chatId)
                        .log();

                messageHandler.handle(message);
            }
        }
    }

    private boolean isCommand(Message message) {
        String text = message.text();

        if (text == null || text.isBlank()) {
            return false;
        }

        return text.startsWith("/");
    }
}
