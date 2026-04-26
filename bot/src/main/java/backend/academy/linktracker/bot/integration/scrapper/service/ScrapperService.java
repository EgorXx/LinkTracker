package backend.academy.linktracker.bot.integration.scrapper.service;

import backend.academy.linktracker.bot.entity.Link;
import backend.academy.linktracker.bot.integration.scrapper.client.ScrapperHttpClient;
import backend.academy.linktracker.bot.integration.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.bot.integration.scrapper.dto.LinkResponse;
import backend.academy.linktracker.bot.integration.scrapper.dto.RemoveLinkRequest;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ScrapperService {
    private final ScrapperHttpClient scrapperHttpClient;

    public Link addTrackLink(Long chatId, String link, List<String> tags) {
        AddLinkRequest addLinkRequest = new AddLinkRequest(link, tags);
        LinkResponse linkResponse = scrapperHttpClient.addLink(chatId, addLinkRequest);
        return new Link(linkResponse.url(), linkResponse.tags());
    }

    public Link deleteTrackLink(Long chatId, String link) {
        RemoveLinkRequest removeLinkRequest = new RemoveLinkRequest(link);
        LinkResponse linkResponse = scrapperHttpClient.deleteLink(chatId, removeLinkRequest);
        return new Link(linkResponse.url(), linkResponse.tags());
    }

    public void registerChat(Long chatId) {
        scrapperHttpClient.registerChat(chatId);
    }

    public void deleteChat(Long chatId) {
        scrapperHttpClient.deleteChat(chatId);
    }

    public List<Link> getAllTrackLinks(Long chatId, String tag) {
        Optional<String> tagParam = Optional.ofNullable(tag);

        List<LinkResponse> linkResponses = scrapperHttpClient.getTrackLinks(chatId, tagParam);

        return linkResponses.stream().map(l -> new Link(l.url(), l.tags())).toList();
    }
}
