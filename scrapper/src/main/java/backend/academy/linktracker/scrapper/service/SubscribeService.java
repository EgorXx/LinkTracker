package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.entity.SubscribeView;
import backend.academy.linktracker.scrapper.exception.ChatOrLinkNotFoundException;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubscribeService {
    private final SubscribeRepository subscribeRepository;
    private final ChatService chatService;
    private final LinkService linkService;

    public List<Long> getChatsByTrackLink(Link link) {
        return subscribeRepository.findChatIdsByLinkId(link.getId());
    }

    public List<SubscribeView> getSubscribeViewsByChatId(Long chatId) {
        return subscribeRepository.findSubscribeViewsByChatId(chatId);
    }

    public List<SubscribeView> getSubscribeViewsByChatIdAndTag(Long chatId, String tag) {
        return subscribeRepository.findSubscribeViewsByChatIdAndTag(chatId, tag);
    }

    public boolean existsSubscribe(Long chatId, Long linkId) {
        return subscribeRepository.findByChatIdAndLinkId(chatId, linkId).isPresent();
    }

    @Transactional
    public void subscribe(Long chatId, Long linkId, List<String> tags) {
        Chat chat = chatService.getChatOrThrow(chatId);
        Link link = linkService.getLinkOrThrow(linkId);

        Subscribe subscribe = new Subscribe(null, chat, link, tags);

        subscribeRepository.save(subscribe);
    }

    @Transactional
    public void unsubscribe(Long chatId, Long linkId) {
        subscribeRepository.deleteByChatIdAndLinkId(chatId, linkId);
    }

    public Subscribe getSubscribeOrThrow(Long chatId, Long linkId) {
        return subscribeRepository.findByChatIdAndLinkId(chatId, linkId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Подписка не найдена")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .addKeyValue(LogKey.LINK_ID, linkId)
                    .log();

            return new ChatOrLinkNotFoundException(chatId, linkId);
        });
    }

    public boolean existsSubscribeOnLink(Link link) {
        return subscribeRepository.existsByLinkId(link.getId());
    }
}
