package backend.academy.linktracker.scrapper.integration.providers.stackoverflow.entity;

import java.util.List;

public record StackOverflowQuestionDetails(
        StackOverflowQuestion question,
        List<StackOverflowQuestionAnswer> answers,
        List<StackOverflowQuestionComment> comments) {}
