package backend.academy.linktracker.scrapper;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import backend.academy.linktracker.scrapper.repository.orm.OrmLinkRepository;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.TestPropertySource;

@TestPropertySource(properties = "app.db.access-type=ORM")
class OrmLinkRepositoryTest extends BaseLinkRepositoryTest {
    @Test
    void accessType_shouldUseOrmImplementation() {
        assertThat(linkRepository).isInstanceOf(OrmLinkRepository.class);
    }
}
