package backend.academy.linktracker.scrapper.notify.dto;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;

public record NotifyLinkUpdateDto(Link link, List<Long> chatIds, String description) {}
