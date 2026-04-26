package backend.academy.linktracker.scrapper.integration;

import backend.academy.linktracker.scrapper.concurrency.dto.ResultLinksUpdates;
import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;

public interface LinkUpdatesProvider {
    ResultLinksUpdates checkUpdates(List<Link> links);

    boolean isAllowedDomain(String domain);

    String getDomain();

    String initializeLinkPayload(String url);
}
