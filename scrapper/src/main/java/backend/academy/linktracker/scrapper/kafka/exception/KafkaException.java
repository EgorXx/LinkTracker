package backend.academy.linktracker.scrapper.kafka.exception;

public class KafkaException extends RuntimeException {
    public KafkaException(String message) {
        super(message);
    }
}
