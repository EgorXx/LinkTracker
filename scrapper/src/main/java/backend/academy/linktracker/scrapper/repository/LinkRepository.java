package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import java.util.Optional;

public interface LinkRepository {
    List<Link> findByDomain(String domain);

    List<Link> findByDomain(String domain, long lastLinkId, long size);

    Link save(Link link);

    Optional<Link> findById(Long id);

    Optional<Link> findByUrl(String url);

    void updateAllPayload(List<Link> links);

    void deleteById(Long id);

    List<Link> findAll();

    void deleteAll();
}
