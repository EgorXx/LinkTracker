package backend.academy.linktracker.scrapper.exception;

import org.springframework.http.HttpStatus;

public class LinkNotFoundException extends ScrapperServiceException {
    public LinkNotFoundException(Long id) {
        super("Ссылка c id: " + id + " не найдена", "Ссылка не найдена", HttpStatus.NOT_FOUND.value() + "");
    }

    public LinkNotFoundException(String url) {
        super("Ссылка: " + url + " не найдена", "Ссылка не найдена", HttpStatus.NOT_FOUND.value() + "");
    }
}
