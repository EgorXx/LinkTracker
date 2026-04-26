package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.util;

import java.net.URI;
import lombok.experimental.UtilityClass;

@UtilityClass
public class UrlParser {
    public static long parseQuestionId(String url) {
        URI uri = URI.create(url);
        String[] parts = uri.getPath().split("/");

        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equals("questions") && i + 1 < parts.length) {
                return Long.parseLong(parts[i + 1]);
            }
        }
        throw new IllegalArgumentException("Неправильный StackOverflow URL: " + url);
    }
}
