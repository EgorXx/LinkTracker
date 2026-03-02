package backend.academy.linktracker.bot.service;

import backend.academy.linktracker.bot.entity.User;
import backend.academy.linktracker.bot.repository.UserRepository;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserService {
    private final UserRepository userRepository;

    public UserService(@Qualifier("inMemoryUserRepository") UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void registerUser(Long id, Long chatId) {
        log.atDebug()
                .setMessage("Регистрация пользователя")
                .addKeyValue("userId", id)
                .addKeyValue("charId", chatId)
                .log();

        User user = new User(id, chatId);

        Optional<User> optionalUser = userRepository.findById(user.getId());

        if (optionalUser.isPresent()) {
            userRepository.updateById(user.getId(), user);
            return;
        }

        userRepository.save(user);
    }
}
