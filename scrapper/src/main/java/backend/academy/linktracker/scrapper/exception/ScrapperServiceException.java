package backend.academy.linktracker.scrapper.exception;

public class ScrapperServiceException extends RuntimeException {
    private final String description;
    private final String code;

    public ScrapperServiceException(String message, String description, String code) {
        this.description = description;
        this.code = code;
        super(message);
    }

    public String getDescription() {
        return description;
    }

    public String getCode() {
        return code;
    }
}
