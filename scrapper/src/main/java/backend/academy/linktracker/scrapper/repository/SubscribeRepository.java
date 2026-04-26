package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.entity.SubscribeView;
import java.util.List;
import java.util.Optional;

public interface SubscribeRepository {
    List<Long> findChatIdsByLinkId(Long linkId);

    void save(Subscribe subscribe);

    List<SubscribeView> findSubscribeViewsByChatId(Long chatId);

    List<SubscribeView> findSubscribeViewsByChatIdAndTag(Long chatId, String tag);

    void deleteByChatIdAndLinkId(Long chatId, Long linkId);

    Optional<Subscribe> findByChatIdAndLinkId(Long chatId, Long linkId);

    boolean existsByLinkId(Long linkId);

    void deleteAll();

    void saveTag(Long subscribeId, String tag);

    List<String> findTagsBySubscribeId(Long subscribeId);

    void deleteTag(Long subscribeId, String tag);
}
