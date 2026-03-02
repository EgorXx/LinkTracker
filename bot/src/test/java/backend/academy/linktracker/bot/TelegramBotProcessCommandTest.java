package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.handler.CommandHandler;
import backend.academy.linktracker.bot.handler.DispatcherHandler;
import backend.academy.linktracker.bot.handler.impl.HelpCommandProcessor;
import backend.academy.linktracker.bot.handler.impl.StartCommandProcessor;
import backend.academy.linktracker.bot.service.UserService;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.util.MessageUtil;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.utility.BotUtils;
import java.util.List;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TelegramBotProcessCommandTest implements WithAssertions {

    @Mock
    private TelegramSender telegramSender;

    @Mock
    private UserService userService;

    private DispatcherHandler dispatcherHandler;

    private CommandHandler commandHandler;

    @BeforeEach
    void init() {
        StartCommandProcessor startCommandProcessor = new StartCommandProcessor(telegramSender, userService);
        HelpCommandProcessor helpCommandProcessor = new HelpCommandProcessor(telegramSender);

        commandHandler = new CommandHandler(telegramSender, List.of(startCommandProcessor, helpCommandProcessor));

        dispatcherHandler = new DispatcherHandler(commandHandler, telegramSender);
    }

    @Test
    public void sholudHandleStartCommand() {
        Long chatId = 123L;
        Update startCommandUpdate = createFakeUpdate("/start", chatId);

        dispatcherHandler.handleUpdate(startCommandUpdate);

        Mockito.verify(telegramSender, Mockito.times(1)).sendMessage(chatId, MessageUtil.getMessageStartCommand());
    }

    @Test
    public void sholudHandleHelpCommand() {
        Long chatId = 123L;
        Update helpCommandUpdate = createFakeUpdate("/help", chatId);

        dispatcherHandler.handleUpdate(helpCommandUpdate);

        Mockito.verify(telegramSender, Mockito.times(1)).sendMessage(chatId, MessageUtil.getMessageHelpCommand());
    }

    @Test
    public void sholudHandleUnknownCommand() {
        Long chatId = 123L;
        Update unknownCommandMessage = createFakeUpdate("/unknownCommand", chatId);

        dispatcherHandler.handleUpdate(unknownCommandMessage);

        Mockito.verify(telegramSender, Mockito.times(1)).sendMessage(chatId, MessageUtil.getMessageUnknownCommand());
    }

    private Update createFakeUpdate(String command, Long chatId) {
        String json = String.format("""
            {
              "update_id": 99999,
              "message": {
                "message_id": 1,
                "from": {
                  "id": 12345,
                  "is_bot": false,
                  "first_name": "TestUser"
                },
                "chat": {
                  "id": %d,
                  "type": "private"
                },
                "text": "%s"
              }
            }
            """, chatId, command);

        return BotUtils.parseUpdate(json);
    }
}
