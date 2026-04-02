package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    List<Link> findByDomain(String domain);

    Link save(Link link);

    Optional<Link> findById(Long id);

    Optional<Link> findByUrl(String url);

    void updatePayloadById(Long id, String payload);

    void deleteById(Long id);

    List<Link> findAll();

    void deleteAll();
}
