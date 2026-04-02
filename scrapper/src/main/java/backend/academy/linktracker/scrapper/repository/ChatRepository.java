package backend.academy.linktracker.scrapper.repository;

import backend.academy.linktracker.scrapper.entity.Chat;
import java.util.List;
import java.util.Optional;

public interface ChatRepository {
    Optional<Chat> findById(Long chatId);

    void save(Chat chat);

    List<Chat> findAll();

    void deleteById(Long chatId);

    void deleteAll();
}
