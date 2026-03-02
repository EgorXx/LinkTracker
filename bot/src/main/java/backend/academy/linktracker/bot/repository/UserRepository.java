package backend.academy.linktracker.bot.repository;

import backend.academy.linktracker.bot.entity.User;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(Long id);

    void save(User user);

    void updateById(Long id, User user);
}
