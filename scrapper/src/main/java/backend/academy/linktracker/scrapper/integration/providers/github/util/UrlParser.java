package backend.academy.linktracker.scrapper.integration.providers.github.util;

import backend.academy.linktracker.scrapper.integration.providers.github.dto.RepoInfo;
import java.net.URI;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UrlParser {
    public static RepoInfo parse(String url) {
        URI uri = URI.create(url.replaceAll("\\.git$", ""));

        String[] pathParts = uri.getPath().split("/");

        if (pathParts.length < 3) {
            throw new IllegalArgumentException("Неправильный GitHub URL: " + url);
        }

        return new RepoInfo(pathParts[1], pathParts[2]);
    }
}
