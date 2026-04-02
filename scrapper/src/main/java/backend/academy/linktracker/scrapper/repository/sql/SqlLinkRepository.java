package backend.academy.linktracker.scrapper.repository.sql;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.sql.mapper.LinkRowMapper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.db", name = "access-type", havingValue = "SQL")
public class SqlLinkRepository implements LinkRepository {
    private final JdbcTemplate jdbcTemplate;
    private final LinkRowMapper linkRowMapper;

    private final String FIND_ALL = "SELECT * FROM link";

    private final String FIND_BY_DOMAIN = "SELECT * FROM link WHERE domain = ?";

    private final String SAVE =
            "INSERT INTO link (url, domain, payload) VALUES (?, ?, ?::jsonb) RETURNING id, url, domain, payload";

    private final String FIND_BY_ID = "SELECT * FROM link WHERE id = ?";

    private final String FIND_BY_URL = "SELECT * FROM link WHERE url = ?";

    private final String DELETE_BY_ID = "DELETE FROM link WHERE id = ?";

    private final String DELETE_ALL = "DELETE FROM link";

    private final String UPDATE_PAYLOAD_BY_ID = """
        UPDATE link
        SET payload = ?::jsonb
        WHERE id = ?
        """;

    @Override
    public List<Link> findByDomain(String domain) {
        return jdbcTemplate.query(FIND_BY_DOMAIN, linkRowMapper, domain);
    }

    @Override
    public Link save(Link link) {
        return jdbcTemplate.queryForObject(SAVE, linkRowMapper, link.getUrl(), link.getDomain(), link.getPayload());
    }

    @Override
    public Optional<Link> findById(Long id) {
        List<Link> result = jdbcTemplate.query(FIND_BY_ID, linkRowMapper, id);

        return result.stream().findFirst();
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        List<Link> result = jdbcTemplate.query(FIND_BY_URL, linkRowMapper, url);

        return result.stream().findFirst();
    }

    @Override
    @Transactional
    public void updatePayloadById(Long id, String payload) {
        jdbcTemplate.update(UPDATE_PAYLOAD_BY_ID, payload, id);
    }

    @Override
    public void deleteById(Long id) {
        jdbcTemplate.update(DELETE_BY_ID, id);
    }

    @Override
    public List<Link> findAll() {
        return jdbcTemplate.query(FIND_ALL, linkRowMapper);
    }

    @Override
    public void deleteAll() {
        jdbcTemplate.update(DELETE_ALL);
    }
}
