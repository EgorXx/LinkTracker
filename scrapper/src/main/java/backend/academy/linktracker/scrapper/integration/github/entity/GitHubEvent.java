package backend.academy.linktracker.scrapper.integration.github.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.node.ObjectNode;

public record GitHubEvent(
        String id,
        String type,
        Actor actor,
        Repo repo,
        ObjectNode payload,
        @JsonProperty("public") Boolean isPublic,
        String created_at) {}
