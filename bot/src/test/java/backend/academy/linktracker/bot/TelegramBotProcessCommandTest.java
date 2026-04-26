package backend.academy.linktracker.bot;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.handler.DispatcherHandler;
import backend.academy.linktracker.bot.service.MessageService;
import backend.academy.linktracker.bot.telegram.TelegramSender;
import backend.academy.linktracker.bot.telegram.properties.BotConfig;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.utility.BotUtils;
import org.assertj.core.api.WithAssertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class TelegramBotProcessCommandTest implements WithAssertions {
    @MockitoBean
    private TelegramBot telegramBot;

    @MockitoBean
    private TelegramSender telegramSender;

    @Autowired
    private DispatcherHandler dispatcherHandler;

    @Autowired
    private MessageService messageService;

    @Autowired
    private BotConfig botConfig;

    @Test
    public void sholudHandleStartCommand() {
        Long chatId = 123L;
        Update startCommandUpdate = createFakeUpdate("/start", chatId);

        dispatcherHandler.handleUpdate(startCommandUpdate);

        Mockito.verify(telegramSender, Mockito.times(1))
                .sendMessage(chatId, messageService.get(MessageKey.COMMAND_START));
    }

    @Test
    public void sholudHandleHelpCommand() {
        Long chatId = 123L;
        Update helpCommandUpdate = createFakeUpdate("/help", chatId);

        dispatcherHandler.handleUpdate(helpCommandUpdate);

        Mockito.verify(telegramSender, Mockito.times(1)).sendMessage(chatId, messageService.buildHelpMessage());
    }

    @Test
    public void sholudHandleUnknownCommand() {
        Long chatId = 123L;
        Update unknownCommandMessage = createFakeUpdate("/unknownCommand", chatId);

        dispatcherHandler.handleUpdate(unknownCommandMessage);

        Mockito.verify(telegramSender, Mockito.times(1))
                .sendMessage(chatId, messageService.get(MessageKey.COMMAND_UNKNOWN));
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
