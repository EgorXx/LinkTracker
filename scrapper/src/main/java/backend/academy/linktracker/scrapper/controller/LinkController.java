package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.service.LinkTrackerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class LinkController {
    private final LinkTrackerService linkTrackerService;

    @GetMapping(value = "/links")
    public ListLinksResponse getTrackLinks(@RequestHeader("Tg-Chat-Id") Long chatId) {
        return linkTrackerService.getAllTrackChatLinks(chatId);
    }

    @PostMapping(value = "/links")
    public LinkResponse trackLink(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody @Valid AddLinkRequest addLinkRequest) {
        return linkTrackerService.trackLink(chatId, addLinkRequest);
    }

    @DeleteMapping(value = "/links")
    public LinkResponse untrackLink(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody @Valid RemoveLinkRequest removeLinkRequest) {
        return linkTrackerService.untrackLink(chatId, removeLinkRequest);
    }
}
