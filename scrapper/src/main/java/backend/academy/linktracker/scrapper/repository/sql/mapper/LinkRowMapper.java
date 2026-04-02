package backend.academy.linktracker.scrapper.repository.sql.mapper;

import backend.academy.linktracker.scrapper.entity.Link;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

@Component
public class LinkRowMapper implements RowMapper<Link> {
    @Override
    public Link mapRow(ResultSet rs, int rowNum) throws SQLException {
        Link link = new Link();

        link.setId(rs.getLong("id"));
        link.setDomain(rs.getString("domain"));
        link.setUrl(rs.getString("url"));
        link.setPayload(rs.getString("payload"));

        return link;
    }
}
