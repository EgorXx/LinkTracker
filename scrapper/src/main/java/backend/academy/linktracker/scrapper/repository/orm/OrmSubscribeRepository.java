package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.entity.SubscribeView;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.JpaSubscribeRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.db", name = "access-type", havingValue = "ORM")
public class OrmSubscribeRepository implements SubscribeRepository {
    private final JpaSubscribeRepository jpaSubscribeRepository;

    @Override
    public List<Long> findChatIdsByLinkId(Long linkId) {
        return jpaSubscribeRepository.findChatIdsByLinkId(linkId);
    }

    @Override
    public void save(Subscribe subscribe) {
        jpaSubscribeRepository.save(subscribe);
    }

    @Override
    public List<SubscribeView> findSubscribeViewsByChatId(Long chatId) {
        return jpaSubscribeRepository.findAllWithTagsByChatId(chatId).stream()
                .map(s -> new SubscribeView(
                        s.getId(), s.getLink().getId(), s.getLink().getUrl(), s.getTags()))
                .toList();
    }

    @Override
    public List<SubscribeView> findSubscribeViewsByChatIdAndTag(Long chatId, String tag) {
        return jpaSubscribeRepository.findAllWithTagsByChatIdAndTag(chatId, tag).stream()
                .map(s -> new SubscribeView(
                        s.getId(), s.getLink().getId(), s.getLink().getUrl(), s.getTags()))
                .toList();
    }

    @Override
    public void deleteByChatIdAndLinkId(Long chatId, Long linkId) {
        jpaSubscribeRepository.deleteByChatIdAndLinkId(chatId, linkId);
    }

    @Override
    public Optional<Subscribe> findByChatIdAndLinkId(Long chatId, Long linkId) {
        return jpaSubscribeRepository.findByChatIdAndLinkId(chatId, linkId);
    }

    @Override
    public boolean existsByLinkId(Long linkId) {
        return jpaSubscribeRepository.existsByLinkId(linkId);
    }

    @Override
    public void deleteAll() {
        jpaSubscribeRepository.deleteAll();
    }

    @Override
    public void saveTag(Long subscribeId, String tag) {
        jpaSubscribeRepository.saveTag(subscribeId, tag);
    }

    @Override
    public List<String> findTagsBySubscribeId(Long subscribeId) {
        return jpaSubscribeRepository
                .findById(subscribeId)
                .orElseThrow(
                        () -> new IllegalArgumentException("Ошибка при получении тегов для подписки: " + subscribeId))
                .getTags();
    }

    @Override
    public void deleteTag(Long subscribeId, String tag) {
        jpaSubscribeRepository.deleteTag(subscribeId, tag);
    }
}
