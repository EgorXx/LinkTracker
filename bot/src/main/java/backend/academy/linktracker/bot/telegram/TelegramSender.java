package backend.academy.linktracker.bot.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.request.SendMessage;
import org.springframework.stereotype.Service;

@Service
public class TelegramSender {
    private final TelegramBot telegramBot;

    public TelegramSender(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    public void sendMessage(long chatId, String text) {
        SendMessage sendMessage = new SendMessage(chatId, text);

        telegramBot.execute(sendMessage);
    }
}
