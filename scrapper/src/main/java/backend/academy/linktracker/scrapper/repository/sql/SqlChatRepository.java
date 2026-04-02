package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.sql.mapper.ChatRowMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.db", name = "access-type", havingValue = "SQL")
public class SqlChatRepository implements ChatRepository {
    private final JdbcTemplate jdbcTemplate;
    private final ChatRowMapper chatRowMapper;

    private final String FIND_BY_ID = "SELECT * FROM chat WHERE id = ?";

    private final String FIND_ALL = "SELECT * FROM chat";

    private final String SAVE = "INSERT INTO chat (id) VALUES (?)";

    private final String DELETE = "DELETE FROM chat WHERE id = ?";

    private final String DELETE_ALL = "DELETE FROM chat";

    @Override
    public Optional<Chat> findById(Long chatId) {
        List<Chat> result = jdbcTemplate.query(FIND_BY_ID, chatRowMapper, chatId);

        return result.stream().findFirst();
    }

    @Override
    public void save(Chat chat) {
        jdbcTemplate.update(SAVE, chat.getId());
    }

    @Override
    public List<Chat> findAll() {
        return jdbcTemplate.query(FIND_ALL, chatRowMapper);
    }

    @Override
    public void deleteById(Long chatId) {
        jdbcTemplate.update(DELETE, chatId);
    }

    @Override
    public void deleteAll() {
        jdbcTemplate.update(DELETE_ALL);
    }
}
