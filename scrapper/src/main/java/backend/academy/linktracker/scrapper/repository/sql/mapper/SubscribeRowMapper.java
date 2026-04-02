package backend.academy.linktracker.scrapper.repository.sql.mapper;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Subscribe;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class SubscribeRowMapper implements RowMapper<Subscribe> {

    @Override
    public Subscribe mapRow(ResultSet rs, int rowNum) throws SQLException {
        Subscribe subscribe = new Subscribe();
        Chat chat = new Chat();
        Link link = new Link();

        subscribe.setId(rs.getLong("id"));

        chat.setId(rs.getLong("chat_id"));

        link.setId(rs.getLong("link_id"));
        link.setUrl(rs.getString("link_url"));
        link.setDomain(rs.getString("link_domain"));
        link.setPayload(rs.getString("link_payload"));

        subscribe.setLink(link);
        subscribe.setChat(chat);

        return subscribe;
    }
}
