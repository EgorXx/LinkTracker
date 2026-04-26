package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.moreThanOrExactly;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import backend.academy.linktracker.scrapper.sheduler.ScrapperSchedulerService;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.annotation.Transactional;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@EnableWireMock({
    @ConfigureWireMock(name = "bot", baseUrlProperties = "app.bot.baseApiUrl"),
    @ConfigureWireMock(name = "github", baseUrlProperties = "app.github.baseApiUrl"),
    @ConfigureWireMock(name = "stackoverflow", baseUrlProperties = "app.stackoverflow.baseApiUrl")
})
@Transactional
@TestPropertySource(properties = {"app.scheduler.enabled=false"})
class IntegrationTest {
    @InjectWireMock("github")
    private WireMockServer githubMock;

    @InjectWireMock("stackoverflow")
    private WireMockServer stackoverflowMock;

    @InjectWireMock("bot")
    private WireMockServer botMock;

    @Autowired
    private ScrapperSchedulerService schedulerService;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscribeRepository subscribeRepository;

    @Autowired
    private ChatRepository chatRepository;

    private static final Long CHAT_ID_TRACKING_GITHUB = 1L;
    private static final Long CHAT_ID_NO_TRACKING = 2L;

    @AfterEach
    void clean() {
        subscribeRepository.deleteAll();
        linkRepository.deleteAll();
        chatRepository.deleteAll();
    }

    @Test
    void shouldSendUpdatesOnlyToUsersTrackingGitHubLinkWithNewIssue() throws InterruptedException {
        Long trackingChatId = 1L;
        Long noTrackingChatId = 2L;

        Link githubLink = new Link(null, "https://github.com/user/repo", "github.com", """
        {
          "lastCreatedAtIssue": "1970-01-03T00:00:00Z",
          "eTag": ""
        }
        """);

        Link savedLink = linkRepository.save(githubLink);

        chatRepository.save(new Chat(trackingChatId));
        chatRepository.save(new Chat(noTrackingChatId));

        subscribeRepository.save(new Subscribe(null, new Chat(trackingChatId), savedLink, List.of()));

        TestTransaction.flagForCommit();
        TestTransaction.end();

        githubMock.stubFor(get(urlPathMatching("/repos/user/repo/issues"))
                .withHeader("If-None-Match", equalTo(""))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("ETag", "\"new-etag-456\"")
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                [
                  {
                    "id": 999,
                    "number": 42,
                    "title": "Test issue title",
                    "user": {
                      "login": "octocat",
                      "id": 1
                    },
                    "state": "open",
                    "comments": 0,
                    "created_at": "2026-03-12T12:00:00Z",
                    "updated_at": "2026-03-12T12:00:00Z",
                    "body": "Test issue body",
                    "html_url": "https://github.com/user/repo/issues/42",
                    "labels": []
                  }
                ]
                """)));

        botMock.stubFor(post(urlEqualTo("/updates"))
                .withRequestBody(matchingJsonPath("$.id"))
                .willReturn(aResponse().withStatus(200)));

        schedulerService.scheduleUpdateCheck();

        System.out.println("schedulerService закончил, начинаю проверку условия");

        await().atMost(3, SECONDS).untilAsserted(() -> {
            botMock.verify(
                    1,
                    postRequestedFor(urlEqualTo("/updates"))
                            .withRequestBody(matchingJsonPath(
                                    "$.id", equalTo(savedLink.getId().toString())))
                            .withRequestBody(matchingJsonPath("$.tgChatIds.size()", equalTo("1")))
                            .withRequestBody(
                                    matchingJsonPath("$.tgChatIds[0]", equalTo(CHAT_ID_TRACKING_GITHUB.toString())))
                            .withRequestBody(matchingJsonPath("$.url", equalTo("https://github.com/user/repo")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Title: Test issue title")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Author: octocat")))
                            .withRequestBody(
                                    matchingJsonPath("$.description", containing("Preview: Test issue body"))));
        });

        await().atMost(3, SECONDS).untilAsserted(() -> {
            githubMock.verify(
                    1,
                    getRequestedFor(urlPathMatching("/repos/user/repo/issues"))
                            .withHeader("If-None-Match", equalTo("")));
        });
    }

    @Test
    void shouldSendUpdatesOnlyToUsersTrackingStackOverflowLinkWithNewAnswer() {
        Long trackingChatId = 10L;
        Long noTrackingChatId = 20L;

        Link stackOverflowLink = new Link(
                null,
                "https://stackoverflow.com/questions/79920500/how-to-send-terminal-errors-directly-to-github-copilot-chat-in-vs-code-without-manual-copy-paste",
                "stackoverflow.com",
                """
                {
                  "answerCreationDate": "0",
                  "commentCreationDate": "0"
                }
                """);

        Link savedLink = linkRepository.save(stackOverflowLink);

        chatRepository.save(new Chat(trackingChatId));
        chatRepository.save(new Chat(noTrackingChatId));

        subscribeRepository.save(new Subscribe(null, new Chat(trackingChatId), savedLink, List.of()));

        TestTransaction.flagForCommit();
        TestTransaction.end();

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79920500"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                {
                  "items": [
                    {
                      "owner": {
                        "display_name": "Mayank Saini"
                      },
                      "last_activity_date": 1775410192,
                      "creation_date": 1775399536,
                      "question_id": 79920500,
                      "title": "How to send terminal errors directly to GitHub Copilot Chat in VS Code without manual copy-paste"
                    }
                  ]
                }
                """)));

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79920500/answers"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                {
                  "items": [
                    {
                      "owner": {
                        "display_name": "EgorSorokin"
                      },
                      "creation_date": 1775464271,
                      "question_id": 79920500,
                      "body_markdown": "This is a very interesting question, I want to wait for an answer and find out."
                    }
                  ]
                }
                """)));

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79920500/comments"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                {
                  "items": []
                }
                """)));

        botMock.stubFor(post(urlEqualTo("/updates"))
                .withRequestBody(matchingJsonPath("$.id"))
                .willReturn(aResponse().withStatus(200)));

        schedulerService.scheduleUpdateCheck();

        await().atMost(3, SECONDS).untilAsserted(() -> {
            botMock.verify(
                    1,
                    postRequestedFor(urlEqualTo("/updates"))
                            .withRequestBody(matchingJsonPath(
                                    "$.id", equalTo(savedLink.getId().toString())))
                            .withRequestBody(matchingJsonPath("$.tgChatIds.size()", equalTo("1")))
                            .withRequestBody(matchingJsonPath("$.tgChatIds[0]", equalTo(trackingChatId.toString())))
                            .withRequestBody(
                                    matchingJsonPath(
                                            "$.url",
                                            equalTo(
                                                    "https://stackoverflow.com/questions/79920500/how-to-send-terminal-errors-directly-to-github-copilot-chat-in-vs-code-without-manual-copy-paste")))
                            .withRequestBody(
                                    matchingJsonPath(
                                            "$.description",
                                            containing(
                                                    "Тема вопроса: How to send terminal errors directly to GitHub Copilot Chat in VS Code without manual copy-paste")))
                            .withRequestBody(
                                    matchingJsonPath("$.description", containing("Владелец вопроса: Mayank Saini")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Новый ответ:")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Автор ответа: EgorSorokin")))
                            .withRequestBody(matchingJsonPath(
                                    "$.description",
                                    containing("Превью ответа: This is a very interesting question"))));
        });

        stackoverflowMock.verify(1, getRequestedFor(urlPathMatching("/questions/79920500")));
        stackoverflowMock.verify(1, getRequestedFor(urlPathMatching("/questions/79920500/answers")));
        stackoverflowMock.verify(1, getRequestedFor(urlPathMatching("/questions/79920500/comments")));
    }

    @Test
    void shouldSendUpdatesOnlyToUsersTrackingStackOverflowLinkWithNewComment() {
        Long trackingChatId = 100L;
        Long noTrackingChatId = 200L;

        Link stackOverflowLink = new Link(
                null,
                "https://stackoverflow.com/questions/79920500/how-to-send-terminal-errors-directly-to-github-copilot-chat-in-vs-code-without-manual-copy-paste",
                "stackoverflow.com",
                """
                {
                  "answerCreationDate": "0",
                  "commentCreationDate": "0"
                }
                """);

        Link savedLink = linkRepository.save(stackOverflowLink);

        chatRepository.save(new Chat(trackingChatId));
        chatRepository.save(new Chat(noTrackingChatId));

        subscribeRepository.save(new Subscribe(null, new Chat(trackingChatId), savedLink, List.of()));

        TestTransaction.flagForCommit();
        TestTransaction.end();

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79920500"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                {
                  "items": [
                    {
                      "owner": {
                        "display_name": "Mayank Saini"
                      },
                      "last_activity_date": 1775410192,
                      "creation_date": 1775399536,
                      "question_id": 79920500,
                      "title": "How to send terminal errors directly to GitHub Copilot Chat in VS Code without manual copy-paste"
                    }
                  ]
                }
                """)));

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79920500/answers"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                {
                  "items": []
                }
                """)));

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79920500/comments"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                {
                  "items": [
                    {
                      "owner": {
                        "display_name": "EgorSorokin"
                      },
                      "post_type": "question",
                      "creation_date": 1775464271,
                      "post_id": 79920500,
                      "body": "This is a very interesting question, I want to wait for an answer and find out."
                    }
                  ]
                }
                """)));

        botMock.stubFor(post(urlEqualTo("/updates"))
                .withRequestBody(matchingJsonPath("$.id"))
                .willReturn(aResponse().withStatus(200)));

        schedulerService.scheduleUpdateCheck();

        await().atMost(3, SECONDS).untilAsserted(() -> {
            botMock.verify(
                    1,
                    postRequestedFor(urlEqualTo("/updates"))
                            .withRequestBody(matchingJsonPath(
                                    "$.id", equalTo(savedLink.getId().toString())))
                            .withRequestBody(matchingJsonPath("$.tgChatIds.size()", equalTo("1")))
                            .withRequestBody(matchingJsonPath("$.tgChatIds[0]", equalTo(trackingChatId.toString())))
                            .withRequestBody(
                                    matchingJsonPath(
                                            "$.url",
                                            equalTo(
                                                    "https://stackoverflow.com/questions/79920500/how-to-send-terminal-errors-directly-to-github-copilot-chat-in-vs-code-without-manual-copy-paste")))
                            .withRequestBody(
                                    matchingJsonPath(
                                            "$.description",
                                            containing(
                                                    "Тема вопроса: How to send terminal errors directly to GitHub Copilot Chat in VS Code without manual copy-paste")))
                            .withRequestBody(
                                    matchingJsonPath("$.description", containing("Владелец вопроса: Mayank Saini")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Новый комментарий:")))
                            .withRequestBody(
                                    matchingJsonPath("$.description", containing("Автор комментария: EgorSorokin")))
                            .withRequestBody(matchingJsonPath(
                                    "$.description",
                                    containing("Превью комментария: This is a very interesting question"))));
        });

        stackoverflowMock.verify(1, getRequestedFor(urlPathMatching("/questions/79920500")));
        stackoverflowMock.verify(1, getRequestedFor(urlPathMatching("/questions/79920500/answers")));
        stackoverflowMock.verify(1, getRequestedFor(urlPathMatching("/questions/79920500/comments")));
    }

    @Test
    void shouldTruncateGitHubIssuePreviewTo200Characters() {
        Long trackingChatId = 1L;
        Long noTrackingChatId = 2L;

        String longBody = "1".repeat(400);
        String preview200 = longBody.substring(0, 200);
        String preview201 = longBody.substring(0, 201);

        Link githubLink = new Link(null, "https://github.com/user/repo", "github.com", """
        {
          "lastCreatedAtIssue": "1970-01-03T00:00:00Z",
          "eTag": ""
        }
        """);

        Link savedLink = linkRepository.save(githubLink);

        chatRepository.save(new Chat(trackingChatId));
        chatRepository.save(new Chat(noTrackingChatId));

        subscribeRepository.save(new Subscribe(null, new Chat(trackingChatId), savedLink, List.of()));

        TestTransaction.flagForCommit();
        TestTransaction.end();

        githubMock.stubFor(get(urlPathMatching("/repos/user/repo/issues"))
                .withHeader("If-None-Match", equalTo(""))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("ETag", "\"new-etag-456\"")
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                [
                  {
                    "id": 999,
                    "number": 42,
                    "title": "Test issue title",
                    "user": {
                      "login": "octocat",
                      "id": 1
                    },
                    "state": "open",
                    "comments": 0,
                    "created_at": "2026-03-12T12:00:00Z",
                    "updated_at": "2026-03-12T12:00:00Z",
                    "body": "%s",
                    "html_url": "https://github.com/user/repo/issues/42",
                    "labels": []
                  }
                ]
                """.formatted(longBody))));

        botMock.stubFor(post(urlEqualTo("/updates"))
                .withRequestBody(matchingJsonPath("$.id"))
                .willReturn(aResponse().withStatus(200)));

        schedulerService.scheduleUpdateCheck();

        await().atMost(3, SECONDS).untilAsserted(() -> {
            botMock.verify(
                    1,
                    postRequestedFor(urlEqualTo("/updates"))
                            .withRequestBody(matchingJsonPath(
                                    "$.id", equalTo(savedLink.getId().toString())))
                            .withRequestBody(matchingJsonPath("$.tgChatIds.size()", equalTo("1")))
                            .withRequestBody(matchingJsonPath("$.tgChatIds[0]", equalTo(trackingChatId.toString())))
                            .withRequestBody(matchingJsonPath("$.url", equalTo("https://github.com/user/repo")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Title: Test issue title")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Author: octocat")))
                            .withRequestBody(matchingJsonPath("$.description", containing("Preview: " + preview200))));

            var requests = botMock.findAll(postRequestedFor(urlEqualTo("/updates")));
            assertThat(requests).hasSize(1);

            String requestBody = requests.getFirst().getBodyAsString();

            assertThat(requestBody).contains(preview200);
            assertThat(requestBody).doesNotContain(preview201);
        });

        githubMock.verify(
                1,
                getRequestedFor(urlPathMatching("/repos/user/repo/issues")).withHeader("If-None-Match", equalTo("")));
    }

    @Test
    void shouldNotCrashWhenGithubReturnsBrokenJson() {
        Link githubLink = new Link(
                null, "https://github.com/broken/repo", "github.com", "{ \"lastEventId\": \"0\", \"eTag\": \"\" }");
        linkRepository.save(githubLink);

        githubMock.stubFor(get(urlPathMatching("/repos/broken/repo/issues"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[ { \"id\": \"999\", \"type\": \"Не работает печалька :(")));

        assertDoesNotThrow(() -> {
            schedulerService.scheduleUpdateCheck();
        });

        githubMock.verify(1, getRequestedFor(urlPathMatching("/repos/broken/repo/issues")));

        botMock.verify(0, postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void shouldNotCrashWhenStackOverflowReturnsError() {
        Link soLink =
                new Link(null, "https://stackoverflow.com/questions/79900380/swift-string", "stackoverflow.com", """
                {
                  "answerCreationDate": "0",
                  "commentCreationDate": "0"
                }
                """);
        linkRepository.save(soLink);

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79900380"))
                .willReturn(aResponse().withStatus(502).withBody("Bad Gateway")));

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79900380/answers"))
                .willReturn(aResponse().withStatus(502).withBody("Bad Gateway")));

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/comments"))
                .willReturn(aResponse().withStatus(502).withBody("Bad Gateway")));

        assertDoesNotThrow(() -> {
            schedulerService.scheduleUpdateCheck();
        });

        stackoverflowMock.verify(moreThanOrExactly(1), getRequestedFor(urlPathMatching("/questions/79900380")));
    }
}
