package backend.academy.linktracker.scrapper.repository.impl;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.exception.RepositoryException;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements LinkRepository {

    private final Map<Long, Link> links = new HashMap<>();
    private Long idCounter = 0L;

    @Override
    public List<Link> findAllByDomain(String domain) {
        List<Link> list = new ArrayList<>();

        for (Link link : links.values()) {
            if (link.getDomain().equals(domain)) {
                list.add(link);
            }
        }

        return list;
    }

    @Override
    public Link save(Link link) {
        idCounter++;
        link.setId(idCounter);
        links.put(idCounter, link);

        return link;
    }

    @Override
    public Optional<Link> findById(Long id) {
        return Optional.ofNullable(links.get(id));
    }

    @Override
    public Optional<Link> findByUrl(String url) {
        for (Link link : links.values()) {
            if (link.getUrl().equals(url)) {
                return Optional.of(link);
            }
        }

        return Optional.empty();
    }

    @Override
    public void updateById(Long id, Link link) {
        Link link1 = links.get(id);

        if (link1 == null) {
            throw new RepositoryException("Ссылки с id: %s не существует".formatted(id));
        }

        links.put(id, link);
    }

    @Override
    public void updatePayloadById(Long id, String payload) {
        Link link1 = links.get(id);

        if (link1 == null) {
            throw new RepositoryException("Ссылки с id: %s не существует".formatted(id));
        }

        link1.setPayload(payload);
    }

    @Override
    public void removeById(Long id) {
        links.remove(id);
    }

    @Override
    public List<Link> findAll() {
        return links.values().stream().toList();
    }
}
