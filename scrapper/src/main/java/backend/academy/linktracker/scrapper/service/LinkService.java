package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.exception.DataException;
import backend.academy.linktracker.scrapper.exception.LinkNotFoundException;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class LinkService {
    private final LinkRepository linkRepository;

    public Link getLinkOrThrow(String url) {
        return linkRepository.findByUrl(url).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Ссылка по url не найдена")
                    .addKeyValue(LogKey.URL, url)
                    .log();

            return new LinkNotFoundException(url);
        });
    }

    public Link getLinkOrThrow(Long linkId) {
        return linkRepository.findById(linkId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Ссылка по url не найдена")
                    .addKeyValue(LogKey.LINK_ID, linkId)
                    .log();

            return new LinkNotFoundException("linkId - " + linkId);
        });
    }

    @Transactional
    public Link addLink(Link link) {
        try {
            return linkRepository.save(link);
        } catch (DataIntegrityViolationException e) {
            return linkRepository.findByUrl(link.getUrl()).orElseThrow(() -> new LinkNotFoundException(link.getUrl()));
        } catch (Exception e) {
            log.atError()
                    .setMessage("Ошибка сохранения ссылки")
                    .addKeyValue(LogKey.LINK, link.getUrl())
                    .log();

            throw new DataException(
                    "Ошибка при добавлении ссылкки: " + link.getUrl(),
                    "Ошибка добавлении ссылки",
                    HttpStatus.INTERNAL_SERVER_ERROR.value() + "");
        }
    }

    @Transactional
    public void removeLink(Link link) {
        linkRepository.deleteById(link.getId());
    }

    public Optional<Link> getLinkByUrl(String url) {
        return linkRepository.findByUrl(url);
    }

    public List<Link> getLinksByDomain(String domain) {
        return linkRepository.findByDomain(domain);
    }

    public List<Link> getLinksByDomainPagination(String domain, long lastLinkId, long size) {
        return linkRepository.findByDomain(domain, lastLinkId, size);
    }

    @Transactional
    public void updateAllLinksPayload(List<Link> links) {
        linkRepository.updateAllPayload(links);
    }
}
