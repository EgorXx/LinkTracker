package backend.academy.linktracker.scrapper.repository.impl;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatRepository implements ChatRepository {
    private final List<Chat> chats;

    public InMemoryChatRepository() {
        chats = new ArrayList<>();
    }

    @Override
    public Optional<Chat> findByChatId(Long chatId) {
        for (Chat chat : chats) {
            if (chat.getChatId().equals(chatId)) {
                Chat chat1 = new Chat(chat.getChatId());
                return Optional.of(chat1);
            }
        }

        return Optional.empty();
    }

    @Override
    public void save(Chat chat) {
        chats.add(new Chat(chat.getChatId()));
    }

    @Override
    public List<Chat> findAll() {
        List<Chat> list = new ArrayList<>();

        for (Chat chat : chats) {
            list.add(new Chat(chat.getChatId()));
        }

        return list;
    }

    @Override
    public void removeByChatId(Long chatId) {
        Iterator<Chat> iterator = chats.iterator();

        while (iterator.hasNext()) {
            Chat chat = iterator.next();

            if (chat.getChatId().equals(chatId)) {
                iterator.remove();
                break;
            }
        }
    }
}
