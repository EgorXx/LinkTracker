package backend.academy.linktracker.scrapper.concurrency.dto;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@EqualsAndHashCode
@AllArgsConstructor
public class KeySetPaginationLink {
    private long lastLinkId;
    private long size;
}
