package backend.academy.linktracker.scrapper.integration.bot.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.integration.bot.client.BotHttpClient;
import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BotService {
    private final BotHttpClient botHttpClient;

    public void sendUpdates(Link link, List<Long> chatIds, String description) {
        LinkUpdate linkUpdate = new LinkUpdate(link.getId(), link.getUrl(), description, chatIds);

        botHttpClient.postUpdate(linkUpdate);
    }
}
