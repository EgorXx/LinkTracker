package backend.academy.linktracker.scrapper.integration.github.entity;

import backend.academy.linktracker.scrapper.integration.github.dto.GithubLinkPayload;
import backend.academy.linktracker.scrapper.integration.github.dto.RepoInfo;

public record GitHubRequestCheckRepositoryEvents(RepoInfo repoInfo, GithubLinkPayload githubLinkPayload) {}
