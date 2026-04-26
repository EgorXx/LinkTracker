package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.sheduler.ScrapperSchedulerService;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("test")
@Transactional
public abstract class BaseLinkRepositoryTest {

    @Autowired
    protected LinkRepository linkRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private ScrapperSchedulerService schedulerService;

    @Test
    void addLink_shouldSaveToDb() {
        Link link = linkRepository.save(new Link(null, "https://github.com/test/repo", "github.com", "{}"));

        Optional<Link> found = linkRepository.findById(link.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getUrl()).isEqualTo("https://github.com/test/repo");
    }

    @Test
    void deleteLink_shouldRemoveFromDb() {
        Link link = linkRepository.save(new Link(null, "https://github.com/test/repo", "github.com", "{}"));

        linkRepository.deleteById(link.getId());

        assertThat(linkRepository.findById(link.getId())).isEmpty();
    }

    @Test
    void addDuplicateLink_shouldThrowException() {
        linkRepository.save(new Link(null, "https://github.com/test/repo", "github.com", "{}"));

        assertThatThrownBy(
                        () -> linkRepository.save(new Link(null, "https://github.com/test/repo", "github.com", "{}")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void migrations_tablesShouldExist() {
        List<String> expectedTables = List.of("link", "chat", "subscribe", "subscribe_tag");

        expectedTables.forEach(table -> {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM information_schema.tables "
                            + "WHERE table_schema = 'public' AND table_name = ?",
                    Integer.class,
                    table);
            assertThat(count).isEqualTo(1);
        });
    }
}
