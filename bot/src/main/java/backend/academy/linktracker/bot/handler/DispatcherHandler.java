package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.util.TelegramBotUtil;
import backend.academy.linktracker.bot.util.MessageUtil;
import com.pengrad.telegrambot.model.Message;
import com.pengrad.telegrambot.model.Update;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class DispatcherHandler {
    private final CommandHandler commandHandler;
    private final TelegramSender telegramSender;

    public DispatcherHandler(CommandHandler commandHandler, TelegramSender telegramSender) {
        this.commandHandler = commandHandler;
        this.telegramSender = telegramSender;
    }

    public void handleUpdate(Update update) {
        Long userId = TelegramBotUtil.getUserId(update);
        Long chatId = TelegramBotUtil.getChatId(update);

        if (update.message() != null) {
            Message message = update.message();

            if (isCommand(message)) {
                log.atDebug()
                        .setMessage("Пришла команда от пользователя")
                        .addKeyValue("команда", message.text())
                        .addKeyValue("пользователь", userId)
                        .log();

                commandHandler.handle(message);
            } else {
                // Просто заглушка, так как других типов кроме команд пока нет
                log.atDebug()
                        .setMessage("Пришла неизвестная команда")
                        .addKeyValue("комнда", message.text())
                        .addKeyValue("пользователь", userId)
                        .log();

                telegramSender.sendMessage(chatId, MessageUtil.getMessageUnknownCommand());
            }
        }
    }

    private boolean isCommand(Message message) {
        String text = message.text();

        if (text.isBlank()) {
            return false;
        }

        return text.startsWith("/");
    }
}
