package backend.academy.linktracker.scrapper.repository.impl;

import backend.academy.linktracker.scrapper.entity.ChatLink;
import backend.academy.linktracker.scrapper.repository.ChatLinkRepository;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryChatLinkRepositoryImpl implements ChatLinkRepository {

    private final List<ChatLink> chatToLink;

    public InMemoryChatLinkRepositoryImpl() {
        chatToLink = new ArrayList<>();
    }

    @Override
    public List<Long> findChatIdsByLinkId(Long linkId) {
        List<Long> chatIds = new ArrayList<>();

        for (ChatLink chatLink : chatToLink) {
            if (chatLink.getLinkId().equals(linkId)) {
                chatIds.add(chatLink.getChatId());
            }
        }

        return chatIds;
    }

    @Override
    public void save(ChatLink chatLink) {
        chatToLink.add(chatLink);
    }

    @Override
    public List<ChatLink> findALlByChatId(Long chatId) {
        List<ChatLink> chatLinks = new ArrayList<>();

        for (ChatLink chatLink : chatToLink) {
            if (chatLink.getChatId().equals(chatId)) {
                chatLinks.add(chatLink);
            }
        }

        return chatLinks;
    }

    @Override
    public void removeByChatIdAndLinkId(Long chatId, Long linkId) {
        Iterator<ChatLink> iter = chatToLink.iterator();

        while (iter.hasNext()) {
            ChatLink chatLink = iter.next();

            if (chatLink.getLinkId().equals(linkId) && chatLink.getChatId().equals(chatId)) {
                iter.remove();
                return;
            }
        }
    }

    @Override
    public Optional<ChatLink> findByChatIdAndLinkId(Long chatId, Long linkId) {
        for (ChatLink chatLink : chatToLink) {
            if (chatLink.getLinkId().equals(linkId) && chatLink.getChatId().equals(chatId)) {
                return Optional.of(chatLink);
            }
        }

        return Optional.empty();
    }

    @Override
    public boolean existsByLinkId(Long linkId) {
        for (ChatLink chatLink : chatToLink) {
            if (chatLink.getLinkId().equals(linkId)) {
                return true;
            }
        }

        return false;
    }
}
