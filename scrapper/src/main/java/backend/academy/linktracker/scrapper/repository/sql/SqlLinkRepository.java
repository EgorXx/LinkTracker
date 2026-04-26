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

    private final String FIND_BY_DOMAIN_KEYSET_PAGINATION = """
        SELECT *
        FROM link
        WHERE id < ? AND domain = ?
        ORDER BY id DESC
        LIMIT ?
        """;

    private final String UDATE_ALL_PAYLOAD_LINK = """
        UPDATE link
        SET payload = ?::jsonb
        WHERE id = ?
        """;

    @Override
    public List<Link> findByDomain(String domain) {
        return jdbcTemplate.query(FIND_BY_DOMAIN, linkRowMapper, domain);
    }

    @Override
    public List<Link> findByDomain(String domain, long lastLinkId, long size) {
        return jdbcTemplate.query(FIND_BY_DOMAIN_KEYSET_PAGINATION, linkRowMapper, lastLinkId, domain, size);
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
    public void updateAllPayload(List<Link> links) {
        jdbcTemplate.batchUpdate(UDATE_ALL_PAYLOAD_LINK, links, links.size(), (ps, link) -> {
            ps.setString(1, link.getPayload());
            ps.setLong(2, link.getId());
        });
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
