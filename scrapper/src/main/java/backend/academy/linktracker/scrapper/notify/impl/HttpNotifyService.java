package backend.academy.linktracker.scrapper.notify.impl;

import backend.academy.linktracker.scrapper.exception.ExternalApiException;
import backend.academy.linktracker.scrapper.integration.bot.service.BotService;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.notify.NotifyService;
import backend.academy.linktracker.scrapper.notify.dto.NotifyLinkUpdateDto;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(
    prefix = "app.notify",
    name = "type",
    havingValue = "http"
)
public class HttpNotifyService implements NotifyService {
    private final BotService botService;

    @Override
    public void handleLinkUpdates(List<NotifyLinkUpdateDto> linkUpdates) {
        for (NotifyLinkUpdateDto linkUpdateDto : linkUpdates) {
            try {
                botService.sendUpdates(linkUpdateDto.link(), linkUpdateDto.chatIds(), linkUpdateDto.description());
            } catch (ExternalApiException e) {
                log.atWarn()
                        .setMessage("Ошибка отправки обновления")
                        .addKeyValue(LogKey.LINK, linkUpdateDto.link())
                        .addKeyValue(LogKey.DESCRIPTION, e.getDescription())
                        .addKeyValue(LogKey.EXCEPTION_MESSAGE, e.getMessage())
                        .addKeyValue(LogKey.CODE, e.getCode())
                        .log();
            }
        }
    }
}
