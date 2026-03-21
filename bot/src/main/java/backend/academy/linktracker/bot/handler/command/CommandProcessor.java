package backend.academy.linktracker.bot.handler.command;

import com.pengrad.telegrambot.model.Message;

public interface CommandProcessor {
    void process(Message message);

    String getCommand();
}
