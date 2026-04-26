package backend.academy.linktracker.scrapper.integration.providers.github.properties;

import jakarta.validation.constraints.NotEmpty;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "app.github")
@Validated
@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
public class GithubProperties {

    @NotEmpty
    private String token;

    @NotEmpty
    private String apiVersion;

    @NotEmpty
    private String domain;

    @NotEmpty
    private String baseApiUrl;
}
