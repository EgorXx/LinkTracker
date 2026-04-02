package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotExistsException;
import backend.academy.linktracker.scrapper.logging.LogKey;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ChatService {
    private final ChatRepository chatRepository;

    @Transactional
    public void registerChat(Long chatId) {
        log.atDebug()
                .setMessage("Регистрация чата, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        try {
            chatRepository.save(new Chat(chatId));
        } catch (DataIntegrityViolationException e) {
            throw new ChatAlreadyExistsException(chatId);
        }
    }

    @Transactional
    public void deleteChat(Long chatId) {
        log.atDebug()
                .setMessage("Удаление чата, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        getChatOrThrow(chatId);

        chatRepository.deleteById(chatId);
    }

    public Chat getChatOrThrow(Long chatId) {
        return chatRepository.findById(chatId).orElseThrow(() -> {
            log.atWarn()
                    .setMessage("Чат с таким chatId не существует")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            return new ChatNotExistsException(chatId);
        });
    }
}
