package backend.academy.linktracker.bot.telegram;

import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.LinkPreviewOptions;
import com.pengrad.telegrambot.model.request.Keyboard;
import com.pengrad.telegrambot.model.request.ReplyKeyboardMarkup;
import com.pengrad.telegrambot.request.SendMessage;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class TelegramSender {
    private final TelegramBot telegramBot;

    public TelegramSender(TelegramBot telegramBot) {
        this.telegramBot = telegramBot;
    }

    public void sendMessage(long chatId, String text) {
        SendMessage sendMessage =
                new SendMessage(chatId, text).linkPreviewOptions(new LinkPreviewOptions().isDisabled(true));

        telegramBot.execute(sendMessage);
    }

    public void sendMessageWithReplyKeyboard(long chatId, String text, List<String> textKeyboards) {
        String[] stings = textKeyboards.toArray(String[]::new);

        Keyboard replyKeyboard = new ReplyKeyboardMarkup(stings)
                .oneTimeKeyboard(true)
                .resizeKeyboard(true)
                .inputFieldPlaceholder("Выбирите ответ из предложеных");

        SendMessage sendMessage = new SendMessage(chatId, text)
                .replyMarkup(replyKeyboard)
                .linkPreviewOptions(new LinkPreviewOptions().isDisabled(true));

        telegramBot.execute(sendMessage);
    }
}
