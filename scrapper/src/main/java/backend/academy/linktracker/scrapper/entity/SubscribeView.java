package backend.academy.linktracker.scrapper.entity;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubscribeView {
    private Long subscribeId;
    private Long linkId;
    private String url;
    private List<String> tags;
}
