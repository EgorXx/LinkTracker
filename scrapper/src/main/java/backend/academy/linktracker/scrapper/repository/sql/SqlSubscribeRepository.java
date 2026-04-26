package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.entity.SubscribeView;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import backend.academy.linktracker.scrapper.repository.sql.mapper.SubscribeRowMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.db", name = "access-type", havingValue = "SQL")
public class SqlSubscribeRepository implements SubscribeRepository {
    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private final SubscribeRowMapper subscribeRowMapper;

    private final String FIND_CHATIDS_BY_LINK_ID = "SELECT chat_id FROM subscribe WHERE link_id = ?";

    private final String SAVE_SUBSCRIBE = "INSERT INTO subscribe (chat_id, link_id) VALUES (?, ?) RETURNING id";

    private final String SAVE_SUBSCRIBE_TAG = "INSERT INTO subscribe_tag (subscribe_id, tag) VALUES (?, ?)";

    private final String FIND_SUBSCRIBE_WITH_LINK_BY_CHAT_ID = """
        SELECT s.id as subscribe_id, l.id as link_id, l.url
        FROM subscribe s JOIN link l ON s.link_id = l.id
        WHERE s.chat_id = ?""";

    private final String FIND_SUBSCRIBE_WITH_LINK_BY_CHAT_ID_AND_TAG = """
        SELECT s.id as subscribe_id, l.id as link_id, l.url
        FROM subscribe s
            JOIN (
                SELECT st.subscribe_id
                FROM subscribe_tag st
                WHERE tag = ?
            ) st ON s.id = st.subscribe_id
            JOIN link l ON s.link_id = l.id
        WHERE s.chat_id = ?""";

    private final String FIND_BY_CHAT_ID_AND_LINK_ID =
            "SELECT id, chat_id, link_id FROM subscribe WHERE chat_id = ? AND link_id = ?";

    private final String DELETE_SUBSCRIBE_BY_CHAT_ID_AND_LINK_ID =
            "DELETE FROM subscribe WHERE chat_id = ? and link_id = ?";

    private final String DELETE_ALL = "DELETE FROM subscribe";

    private final String SAVE_TAG = "INSERT INTO subscribe_tag (subscribe_id, tag) VALUES (?, ?)";

    private final String FIND_TAGS_BY_SUBSCRIBE_ID = "SELECT tag FROM subscribe_tag WHERE subscribe_id = ?";

    private final String DELETE_TAG = "DELETE FROM subscribe_tag WHERE subscribe_id = ? AND tag = ?";

    private final String EXISTS_BY_LINK_ID = "SELECT EXISTS (SELECT 1 FROM subscribe s WHERE s.link_id = ?)";

    @Override
    public List<Long> findChatIdsByLinkId(Long linkId) {
        return jdbcTemplate.queryForList(FIND_CHATIDS_BY_LINK_ID, Long.class, linkId);
    }

    @Override
    public void save(Subscribe subscribe) {
        Long savedSubscribeId = jdbcTemplate.queryForObject(
                SAVE_SUBSCRIBE,
                Long.class,
                subscribe.getChat().getId(),
                subscribe.getLink().getId());

        for (String tag : subscribe.getTags()) {
            jdbcTemplate.update(SAVE_SUBSCRIBE_TAG, savedSubscribeId, tag);
        }
    }

    @Override
    public List<SubscribeView> findSubscribeViewsByChatId(Long chatId) {
        List<SubscribeView> subscribeViews = jdbcTemplate.query(
                FIND_SUBSCRIBE_WITH_LINK_BY_CHAT_ID,
                (rs, rowNum) -> {
                    SubscribeView subscribeView = new SubscribeView();

                    subscribeView.setSubscribeId(rs.getLong("subscribe_id"));
                    subscribeView.setLinkId(rs.getLong("link_id"));
                    subscribeView.setUrl(rs.getString("url"));
                    return subscribeView;
                },
                chatId);

        List<Long> ids =
                subscribeViews.stream().map(SubscribeView::getSubscribeId).toList();

        Map<Long, List<String>> subscribeId2Tags = findAllTagsBySubscribeIds(ids);

        subscribeViews.forEach(s -> {
            List<String> tags = subscribeId2Tags.getOrDefault(s.getSubscribeId(), new ArrayList<>());
            s.setTags(tags);
        });

        return subscribeViews;
    }

    @Override
    public List<SubscribeView> findSubscribeViewsByChatIdAndTag(Long chatId, String tag) {
        List<SubscribeView> subscribeViews = jdbcTemplate.query(
                FIND_SUBSCRIBE_WITH_LINK_BY_CHAT_ID_AND_TAG,
                (rs, rowNum) -> {
                    SubscribeView subscribeView = new SubscribeView();

                    subscribeView.setSubscribeId(rs.getLong("subscribe_id"));
                    subscribeView.setLinkId(rs.getLong("link_id"));
                    subscribeView.setUrl(rs.getString("url"));
                    return subscribeView;
                },
                chatId,
                tag);

        List<Long> ids =
                subscribeViews.stream().map(SubscribeView::getSubscribeId).toList();

        Map<Long, List<String>> subscribeId2Tags = findAllTagsBySubscribeIds(ids);

        subscribeViews.forEach(s -> {
            List<String> tags = subscribeId2Tags.getOrDefault(s.getSubscribeId(), new ArrayList<>());
            s.setTags(tags);
        });

        return subscribeViews;
    }

    private Map<Long, List<String>> findAllTagsBySubscribeIds(List<Long> ids) {
        if (ids.isEmpty()) {
            return new HashMap<>();
        }

        return namedParameterJdbcTemplate.query(
                "SELECT subscribe_id, tag FROM subscribe_tag WHERE subscribe_id IN (:ids)", Map.of("ids", ids), rs -> {
                    Map<Long, List<String>> map = new HashMap<>();
                    while (rs.next()) {
                        map.computeIfAbsent(rs.getLong("subscribe_id"), k -> new ArrayList<>())
                                .add(rs.getString("tag"));
                    }
                    return map;
                });
    }

    @Override
    public void deleteByChatIdAndLinkId(Long chatId, Long linkId) {
        jdbcTemplate.update(DELETE_SUBSCRIBE_BY_CHAT_ID_AND_LINK_ID, chatId, linkId);
    }

    @Override
    public Optional<Subscribe> findByChatIdAndLinkId(Long chatId, Long linkId) {
        List<Subscribe> result = jdbcTemplate.query(FIND_BY_CHAT_ID_AND_LINK_ID, subscribeRowMapper, chatId, linkId);

        Subscribe subscribe = result.stream().findFirst().orElse(null);

        if (subscribe == null) {
            return Optional.empty();
        }

        Long subscribeId = subscribe.getId();

        List<String> tags = findTagsBySubscribeId(subscribeId);

        subscribe.setTags(tags);

        return Optional.of(subscribe);
    }

    @Override
    public boolean existsByLinkId(Long linkId) {
        Boolean exists = jdbcTemplate.queryForObject(EXISTS_BY_LINK_ID, Boolean.class, linkId);

        return (exists != null) && exists;
    }

    @Override
    public void deleteAll() {
        jdbcTemplate.update(DELETE_ALL);
    }

    @Override
    public void saveTag(Long subscribeId, String tag) {
        jdbcTemplate.update(SAVE_TAG, subscribeId, tag);
    }

    @Override
    public List<String> findTagsBySubscribeId(Long subscribeId) {
        return jdbcTemplate.queryForList(FIND_TAGS_BY_SUBSCRIBE_ID, String.class, subscribeId);
    }

    @Override
    public void deleteTag(Long subscribeId, String tag) {
        jdbcTemplate.update(DELETE_TAG, subscribeId, tag);
    }
}
