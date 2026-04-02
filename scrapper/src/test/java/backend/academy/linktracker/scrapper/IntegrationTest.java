package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.moreThanOrExactly;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.Subscribe;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import backend.academy.linktracker.scrapper.service.ScrapperSchedulerService;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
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
    void shouldSendUpdatesOnlyToUsersTrackingGitHubLinkWithNewEvents() {
        Link githubLink1 = new Link(null, "https://github.com/user/repo", "github.com", """
            {
              "lastEventId": "0",
              "eTag": ""
            }
            """);

        Link savedLink = linkRepository.save(githubLink1);

        chatRepository.save(new Chat(CHAT_ID_TRACKING_GITHUB));
        chatRepository.save(new Chat(CHAT_ID_NO_TRACKING));

        subscribeRepository.save(new Subscribe(null, new Chat(CHAT_ID_TRACKING_GITHUB), savedLink, List.of()));

        githubMock.stubFor(get(urlPathMatching("/repos/user/repo/events"))
                .withHeader("If-None-Match", equalTo(""))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("ETag", "\"new-etag-456\"")
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    [
                      {
                        "id": "999",
                        "type": "PushEvent",
                        "actor": {
                          "id": 1,
                          "login": "octocat"
                        },
                        "repo": {
                          "id": 123456,
                          "name": "user/repo"
                        },
                        "payload": {},
                        "public": true,
                        "created_at": "2026-03-12T12:00:00Z"
                      }
                    ]
                    """)));

        botMock.stubFor(post(urlEqualTo("/updates"))
                .withRequestBody(matchingJsonPath("$.id"))
                .willReturn(aResponse().withStatus(200)));

        schedulerService.scheduleUpdateCheck();

        botMock.verify(
                moreThanOrExactly(1),
                postRequestedFor(urlEqualTo("/updates"))
                        .withRequestBody(matchingJsonPath(
                                "$.id", equalTo(savedLink.getId().toString())))
                        .withRequestBody(matchingJsonPath("$.tgChatIds.size()", equalTo("1")))
                        .withRequestBody(
                                matchingJsonPath("$.tgChatIds[0]", equalTo(CHAT_ID_TRACKING_GITHUB.toString())))
                        .withRequestBody(matchingJsonPath("$.url", equalTo("https://github.com/user/repo"))));

        githubMock.verify(
                1,
                getRequestedFor(urlPathMatching("/repos/user/repo/events")).withHeader("If-None-Match", equalTo("")));
    }

    @Test
    void shouldNotCrashWhenGithubReturns500Error() {
        Link githubLink = new Link(
                null, "https://github.com/error/repo", "github.com", "{ \"lastEventId\": \"0\", \"eTag\": \"\" }");
        linkRepository.save(githubLink);

        githubMock.stubFor(get(urlPathMatching("/repos/error/repo/events"))
                .willReturn(aResponse().withStatus(500).withBody("Internal Server Error")));

        assertDoesNotThrow(() -> {
            schedulerService.scheduleUpdateCheck();
        });

        githubMock.verify(1, getRequestedFor(urlPathMatching("/repos/error/repo/events")));

        botMock.verify(0, postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void shouldNotCrashWhenGithubReturnsBrokenJson() {
        Link githubLink = new Link(
                null, "https://github.com/broken/repo", "github.com", "{ \"lastEventId\": \"0\", \"eTag\": \"\" }");
        linkRepository.save(githubLink);

        githubMock.stubFor(get(urlPathMatching("/repos/broken/repo/events"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[ { \"id\": \"999\", \"type\": \"PushE")));

        assertDoesNotThrow(() -> {
            schedulerService.scheduleUpdateCheck();
        });

        githubMock.verify(1, getRequestedFor(urlPathMatching("/repos/broken/repo/events")));

        botMock.verify(0, postRequestedFor(urlEqualTo("/updates")));
    }

    @Test
    void shouldNotCrashWhenStackOverflowReturnsError() {
        Link soLink = new Link(
                null,
                "https://stackoverflow.com/questions/79900380/swift-string",
                "stackoverflow.com",
                "{ \"lastActivityDate\": \"0\" }");
        linkRepository.save(soLink);

        stackoverflowMock.stubFor(get(urlPathMatching("/questions/79900380"))
                .willReturn(aResponse().withStatus(502).withBody("Bad Gateway")));

        assertDoesNotThrow(() -> {
            schedulerService.scheduleUpdateCheck();
        });

        stackoverflowMock.verify(moreThanOrExactly(1), getRequestedFor(urlPathMatching("/questions/79900380")));

        botMock.verify(0, postRequestedFor(urlEqualTo("/updates")));
    }
}
