package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.orm.jpa.JpaChatRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "app.db", name = "access-type", havingValue = "ORM")
public class OrmChatRepository implements ChatRepository {
    private final JpaChatRepository jpaChatRepository;

    @Override
    public Optional<Chat> findById(Long chatId) {
        return jpaChatRepository.findById(chatId);
    }

    @Override
    public void save(Chat chat) {
        jpaChatRepository.save(chat);
    }

    @Override
    public List<Chat> findAll() {
        return jpaChatRepository.findAll();
    }

    @Override
    public void deleteById(Long chatId) {
        jpaChatRepository.deleteById(chatId);
    }

    @Override
    public void deleteAll() {
        jpaChatRepository.deleteAll();
    }
}
