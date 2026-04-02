package backend.academy.linktracker.scrapper.exception;

public class DataException extends ScrapperServiceException {
    public DataException(String message, String description, String code) {
        super(message, description, code);
    }
}
