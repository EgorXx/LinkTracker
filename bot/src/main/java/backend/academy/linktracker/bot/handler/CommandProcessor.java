package backend.academy.linktracker.bot.handler;

import backend.academy.linktracker.bot.entity.Command;
import com.pengrad.telegrambot.model.Message;

public interface CommandProcessor {
    void process(Message message);

    Command getTypeCommand();
}
