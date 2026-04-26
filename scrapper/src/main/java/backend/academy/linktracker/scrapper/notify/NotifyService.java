package backend.academy.linktracker.scrapper.notify;

import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import backend.academy.linktracker.scrapper.notify.dto.NotifyLinkUpdateDto;
import java.util.List;

public interface NotifyService {
    void handleLinkUpdates(LinkUpdate linkUpdate);
}
