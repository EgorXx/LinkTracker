package backend.academy.linktracker.scrapper.outbox.repository;

import backend.academy.linktracker.scrapper.outbox.entity.OutboxEvent;
import backend.academy.linktracker.scrapper.outbox.entity.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findByOutboxStatus(OutboxStatus status);
    List<OutboxEvent> findByOutboxStatusIn(List<OutboxStatus> outboxStatuses);
}
