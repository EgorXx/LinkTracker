package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaLinkRepository extends JpaRepository<Link, Long> {
    List<Link> findByDomain(String domain);

    Optional<Link> findByUrl(String url);

    @Query(value = """
            SELECT *
            FROM link
            WHERE id < :id AND domain = :domain
            ORDER BY id DESC
            LIMIT :size
            """, nativeQuery = true)
    List<Link> findByDomain(@Param("domain") String domain, @Param("id") long lastLinkId, @Param("size") long size);
}
