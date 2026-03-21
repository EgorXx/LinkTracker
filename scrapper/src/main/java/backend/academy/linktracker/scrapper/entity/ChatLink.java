package backend.academy.linktracker.scrapper.entity;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ChatLink {
    Long chatId;
    Long linkId;
    List<String> tags;
}
