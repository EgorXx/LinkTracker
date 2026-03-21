package backend.academy.linktracker.bot.integration.scrapper.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AddLinkRequest(@NotNull String link, @NotNull List<String> tags) {}
