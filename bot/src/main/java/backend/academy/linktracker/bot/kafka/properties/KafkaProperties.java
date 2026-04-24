package backend.academy.linktracker.bot.kafka.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "spring.kafka")
public record KafkaProperties(
    @NotNull
    Long interval,

    @NotNull
    Long maxAttempts
) {}
