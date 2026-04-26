package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.scrapper.dto.LinkResponse;
import backend.academy.linktracker.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.service.LinkTrackerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class LinkController {
    private final LinkTrackerService linkTrackerService;

    @GetMapping(value = "/links")
    public ListLinksResponse getTrackLinks(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestParam(required = false) String tag) {
        log.atInfo()
                .setMessage("Пришел запрос: get /links")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .addKeyValue(LogKey.TAG, tag)
                .log();

        if (tag == null) {
            return linkTrackerService.getAllTrackChatLinks(chatId);
        }

        return linkTrackerService.getAllTrackChatLinksByTag(chatId, tag);
    }

    @PostMapping(value = "/links")
    public LinkResponse trackLink(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody @Valid AddLinkRequest addLinkRequest) {
        log.atInfo().setMessage("Пришел запрос: post /links").log();

        return linkTrackerService.trackLink(chatId, addLinkRequest);
    }

    @DeleteMapping(value = "/links")
    public LinkResponse untrackLink(
            @RequestHeader("Tg-Chat-Id") Long chatId, @RequestBody @Valid RemoveLinkRequest removeLinkRequest) {
        log.atInfo().setMessage("Пришел запрос: delete /links").log();

        return linkTrackerService.untrackLink(chatId, removeLinkRequest);
    }
}
