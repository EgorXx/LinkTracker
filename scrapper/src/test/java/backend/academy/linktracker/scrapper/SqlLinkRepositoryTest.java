package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.repository.sql.SqlLinkRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.db.access-type=SQL")
class SqlLinkRepositoryTest extends BaseLinkRepositoryTest {

    @Test
    void accessType_shouldUseSqlImplementation() {
        assertThat(linkRepository).isInstanceOf(SqlLinkRepository.class);
    }
}
