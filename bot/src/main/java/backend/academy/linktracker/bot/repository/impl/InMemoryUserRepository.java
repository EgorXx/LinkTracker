package backend.academy.linktracker.bot.repository.impl;

import backend.academy.linktracker.bot.entity.User;
import backend.academy.linktracker.bot.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository("inMemoryUserRepository")
public class InMemoryUserRepository implements UserRepository {
    private final List<User> users;

    public InMemoryUserRepository() {
        users = new ArrayList<>();
    }

    @Override
    public Optional<User> findById(Long id) {
        for (User user : users) {
            if (user.getId().equals(id)) {
                // Возвращаю копию, так как вернув тот же объект, что и в списке, можно его изменить извне
                User user1 = new User(id, user.getChatId());
                return Optional.of(user1);
            }
        }

        return Optional.empty();
    }

    @Override
    public void save(User user) {
        users.add(user);
    }

    @Override
    public void updateById(Long id, User user) {
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(id)) {
                users.set(i, user);
            }
        }
    }
}
