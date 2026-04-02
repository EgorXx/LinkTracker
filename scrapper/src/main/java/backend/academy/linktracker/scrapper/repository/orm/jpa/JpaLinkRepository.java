package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaLinkRepository extends JpaRepository<Link, Long> {
    List<Link> findByDomain(String domain);

    Optional<Link> findByUrl(String url);

    @Modifying(clearAutomatically = true)
    @Query(value = "UPDATE link SET payload = CAST(:payload AS jsonb) WHERE id = :id", nativeQuery = true)
    void updatePayloadById(@Param("id") Long id, @Param("payload") String payload);
}
