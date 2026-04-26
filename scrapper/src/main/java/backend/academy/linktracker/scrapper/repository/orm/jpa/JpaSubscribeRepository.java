package backend.academy.linktracker.scrapper.repository.orm.jpa;

import backend.academy.linktracker.scrapper.entity.Subscribe;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface JpaSubscribeRepository extends JpaRepository<Subscribe, Long> {
    @Query("""
        SELECT c.id
        FROM Subscribe s
            JOIN s.chat c
            JOIN s.link l
        WHERE l.id = :linkId
    """)
    List<Long> findChatIdsByLinkId(@Param("linkId") Long linkId);

    void deleteByChatIdAndLinkId(Long chatId, Long linkId);

    @Query("""
        SELECT s
        FROM Subscribe s
            JOIN FETCH s.chat
            JOIN FETCH s.link
        WHERE s.chat.id = :chatId AND s.link.id = :linkId
    """)
    Optional<Subscribe> findByChatIdAndLinkId(@Param("chatId") Long chatId, @Param("linkId") Long linkId);

    boolean existsByLinkId(Long linkId);

    @Modifying(clearAutomatically = true)
    @Query(value = "INSERT INTO subscribe_tag (subscribe_id, tag) VALUES (?, ?)", nativeQuery = true)
    void saveTag(Long subscribeId, String tag);

    @Query("""
        SELECT s
        FROM Subscribe s
            JOIN FETCH s.chat
            JOIN FETCH s.link
            LEFT JOIN FETCH s.tags
        WHERE s.chat.id = :chatId
    """)
    List<Subscribe> findAllWithTagsByChatId(@Param("chatId") Long chatId);

    @Query("""
        SELECT s
        FROM Subscribe s
            JOIN FETCH s.chat
            JOIN FETCH s.link
            LEFT JOIN FETCH s.tags
        WHERE s.chat.id = :chatId AND :tag member of s.tags
    """)
    List<Subscribe> findAllWithTagsByChatIdAndTag(@Param("chatId") Long chatId, @Param("tag") String tag);

    @Modifying(clearAutomatically = true)
    @Query(value = "DELETE FROM subscribe_tag WHERE subscribe_id = ? AND tag = ?", nativeQuery = true)
    void deleteTag(Long subscribeId, String tag);
}
