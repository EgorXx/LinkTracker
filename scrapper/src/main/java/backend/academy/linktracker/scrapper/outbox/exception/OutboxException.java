package backend.academy.linktracker.scrapper.outbox.exception;

public class OutboxException extends RuntimeException {
    public OutboxException(String message) {
        super(message);
    }
}
