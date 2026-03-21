package backend.academy.linktracker.scrapper.event;

import backend.academy.linktracker.scrapper.entity.Link;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class LinksUpdateEvent {
    private List<Link> links;
}
