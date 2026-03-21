package backend.academy.linktracker.bot.runner;

import backend.academy.linktracker.bot.handler.DispatcherHandler;
import com.pengrad.telegrambot.TelegramBot;
import com.pengrad.telegrambot.UpdatesListener;
import com.pengrad.telegrambot.model.Update;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class BotUpdateListenerRunner implements ApplicationRunner {
    private final TelegramBot telegramBot;
    private final DispatcherHandler dispatcherHandler;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.atInfo().setMessage("Инициализация слушателя обновлений").log();

        telegramBot.setUpdatesListener(list -> {
            for (Update update : list) {
                dispatcherHandler.handleUpdate(update);
            }

            return UpdatesListener.CONFIRMED_UPDATES_ALL;
        });
    }
}
