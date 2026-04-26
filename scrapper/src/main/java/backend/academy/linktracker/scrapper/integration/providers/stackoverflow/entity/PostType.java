package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum PostType {
    QUESTION("question"),
    ANSWER("answer"),
    ARTICLE("article");

    private final String value;

    PostType(final String value) {
        this.value = value;
    }

    @JsonCreator
    public PostType fromValue(String value) {
        for (PostType postType : values()) {
            if (postType.value.equals(value)) {
                return postType;
            }
        }

        throw new IllegalArgumentException("Не удалось найти PostType по значению: " + value);
    }

    @JsonValue
    public String toValue() {
        return this.value;
    }
}
