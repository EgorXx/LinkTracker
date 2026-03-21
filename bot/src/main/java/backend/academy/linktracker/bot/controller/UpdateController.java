package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.dto.LinkUpdate;
import backend.academy.linktracker.bot.service.BotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
public class UpdateController {
    private final BotService botService;

    @PostMapping(value = "/updates")
    public void updates(@RequestBody @Valid LinkUpdate linkUpdate) {
        log.atInfo().setMessage("Пришел запрос: post /updates").log();

        botService.handleUpdates(linkUpdate);
    }
}
