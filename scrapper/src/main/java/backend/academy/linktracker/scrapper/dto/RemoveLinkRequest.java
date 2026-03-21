package backend.academy.linktracker.scrapper.dto;

import jakarta.validation.constraints.NotNull;

public record RemoveLinkRequest(@NotNull String link) {}
