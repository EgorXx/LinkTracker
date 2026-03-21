package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.LogKey;
import backend.academy.linktracker.scrapper.exception.ChatAlreadyExistsException;
import backend.academy.linktracker.scrapper.exception.ChatNotExistsException;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    private final ChatRepository chatRepository;

    public void registerChat(Long chatId) {
        log.atDebug()
                .setMessage("Регистрация чата, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        if (chatRepository.findByChatId(chatId).isPresent()) {
            log.atError()
                    .setMessage("Чат с таким chatId уже существует, ")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            throw new ChatAlreadyExistsException(chatId);
        }

        Chat chat = new Chat(chatId);
        chatRepository.save(chat);
    }

    public void deleteChat(Long chatId) {
        log.atDebug()
                .setMessage("Удаление чата, ")
                .addKeyValue(LogKey.CHAT_ID, chatId)
                .log();

        Chat chat = chatRepository.findByChatId(chatId).orElseThrow(() -> {
            log.atError()
                    .setMessage("Чат с таким chatId не существует, ")
                    .addKeyValue(LogKey.CHAT_ID, chatId)
                    .log();

            return new ChatNotExistsException(chatId);
        });

        chatRepository.removeByChatId(chat.getChatId());
    }
}
