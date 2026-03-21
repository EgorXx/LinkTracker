package backend.academy.linktracker.bot.integration.scrapper.dto;

import java.util.List;

public record ListLinksResponse(List<LinkResponse> links, Integer size) {}
