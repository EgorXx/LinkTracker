package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.entity.ChatLink;
import java.util.List;
import java.util.Optional;

public interface ChatLinkRepository {
    List<Long> findChatIdsByLinkId(Long linkId);

    void save(ChatLink chatLink);

    List<ChatLink> findALlByChatId(Long chatId);

    void removeByChatIdAndLinkId(Long chatId, Long linkId);

    Optional<ChatLink> findByChatIdAndLinkId(Long chatId, Long linkId);

    boolean existsByLinkId(Long linkId);
}
