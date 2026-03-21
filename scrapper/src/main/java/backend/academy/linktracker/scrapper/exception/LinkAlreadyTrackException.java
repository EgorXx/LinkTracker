package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatus;

public class LinkAlreadyTrackException extends ScrapperServiceException {
    public LinkAlreadyTrackException(String url) {

        super("Ссылка: " + url + " уже отслеживается", "Ссылка уже отслеживается", HttpStatus.CONFLICT.value() + "");
    }
}
