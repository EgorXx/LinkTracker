package backend.academy.linktracker.bot.integration.scrapper.dto;

import jakarta.validation.constraints.NotNull;

public record RemoveLinkRequest(@NotNull String link) {}
