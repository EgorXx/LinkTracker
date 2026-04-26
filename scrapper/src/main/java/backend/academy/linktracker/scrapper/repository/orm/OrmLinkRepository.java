package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.JpaLinkRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.PersistenceException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Slf4j
@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.db", name = "access-type", havingValue = "ORM")
public class OrmLinkRepository implements LinkRepository {
    private final JpaLinkRepository jpaLinkRepository;

    @PersistenceContext
    private final EntityManager entityManager;

    @Override
    public List<Link> findByDomain(String domain) {
        return jpaLinkRepository.findByDomain(domain);
    }

    @Override
    public List<Link> findByDomain(String domain, long lastLinkId, long size) {
        return jpaLinkRepository.findByDomain(domain, lastLinkId, size);
    }

    @Override
    public Link save(Link link) {
        try {
            entityManager.persist(link);
            entityManager.flush();
            return link;
        } catch (PersistenceException e) {
            if (isUniqueConstraintViolation(e)) {
                return jpaLinkRepository
                        .findByUrl(link.getUrl())
                        .orElseThrow(() -> new IllegalStateException("Link exists, but not found: " + link.getUrl()));
            }

            throw e;
        }
    }

    @Override
    public Optional<Link> findById(Long id) {
        return jpaLinkRepository.findById(id);
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        return jpaLinkRepository.findByUrl(url);
    }

    @Override
    public void updateAllPayload(List<Link> links) {
        int batchSize = 50;
        int count = 0;

        for (Link linkUpdate : links) {
            Link link = entityManager.find(Link.class, linkUpdate.getId());

            link.setPayload(linkUpdate.getPayload());

            count++;
            if (count % batchSize == 0) {
                entityManager.flush();
                entityManager.clear();
                count = 0;
            }
        }

        entityManager.flush();
        entityManager.clear();
    }

    @Override
    public void deleteById(Long id) {
        jpaLinkRepository.deleteById(id);
    }

    @Override
    public List<Link> findAll() {
        return jpaLinkRepository.findAll();
    }

    @Override
    public void deleteAll() {
        jpaLinkRepository.deleteAll();
    }

    private boolean isUniqueConstraintViolation(PersistenceException e) {
        return e.getCause() instanceof ConstraintViolationException;
    }
}
