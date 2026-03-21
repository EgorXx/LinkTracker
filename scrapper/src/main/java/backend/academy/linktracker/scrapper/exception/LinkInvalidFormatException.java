package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatus;

public class LinkInvalidFormatException extends ScrapperServiceException {
    public LinkInvalidFormatException(String url) {
        super(
                "Ссылка: " + url + " имеет недопустимый формат",
                "Ссылка имеет неверный формат",
                HttpStatus.BAD_REQUEST.value() + "");
    }
}
