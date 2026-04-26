package backend.academy.linktracker.scrapper.concurrency.dto;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import java.util.Map;

public record ResultLinksUpdates(Map<Link, List<String>> linksUpdates) {}
