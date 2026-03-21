package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.containing;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.matchingJsonPath;
import static com.github.tomakehurst.wiremock.client.WireMock.notContaining;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

import backend.academy.linktracker.bot.entity.MessageKey;
import backend.academy.linktracker.bot.handler.DispatcherHandler;
import backend.academy.linktracker.bot.runner.BotUpdateListenerRunner;
import backend.academy.linktracker.bot.runner.SetBotCommandsRunner;
import backend.academy.linktracker.bot.service.MessageService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.pengrad.telegrambot.model.Update;
import com.pengrad.telegrambot.utility.BotUtils;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@EnableWireMock({
    @ConfigureWireMock(name = "scrapper-client", baseUrlProperties = "app.scrapper.base-url"),
    @ConfigureWireMock(name = "telegram", filesUnderClasspath = "wiremock/telegram")
})
@ActiveProfiles("test")
class IntegrationTest {
    @InjectWireMock("scrapper-client")
    private WireMockServer scrapperMock;

    @InjectWireMock("telegram")
    private WireMockServer telegramMock;

    @MockitoBean
    private SetBotCommandsRunner commandRunner;

    @MockitoBean
    private BotUpdateListenerRunner listenerRunner;

    @Autowired
    private DispatcherHandler dispatcherHandler;

    private final Long CHAT_ID = 1L;

    @Autowired
    private MessageService messageService;

    @Test
    void shouldTrackCorrectLinkAndSendSuccessMessageToUser() {
        scrapperMock.stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    {
                      "id": 1,
                      "url": "https://github.com/user/repo",
                      "tags": ["java"]
                    }
                """)));

        telegramMock.stubFor(post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "/track"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "https://github.com/user/repo"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "да"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "java"));

        scrapperMock.verify(
                1,
                postRequestedFor(urlEqualTo("/links"))
                        .withRequestBody(matchingJsonPath("$.link", equalTo("https://github.com/user/repo"))));

        String expectedText = encodeMessage("Ссылка успешно сохранена");

        telegramMock.verify(
                1,
                postRequestedFor(urlPathMatching("/bot.*/sendMessage"))
                        .withRequestBody(containing("chat_id=" + CHAT_ID))
                        .withRequestBody(containing("text=" + expectedText)));
    }

    @Test
    void shouldTrackIncorrectLinkAndSendErrorMessageToUser() {
        telegramMock.stubFor(post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "/track"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "tbank://github.com/user/repo"));

        String expectedText = encodeMessage(messageService.get(MessageKey.COMMAND_WRONG_URL_FORMAT));

        telegramMock.verify(
                1,
                postRequestedFor(urlPathMatching("/bot.*/sendMessage"))
                        .withRequestBody(containing("chat_id=" + CHAT_ID))
                        .withRequestBody(containing("text=" + expectedText)));
    }

    @Test
    void shouldTrackAlreadyTrackLinkAndSendErrorMessageToUser() {
        scrapperMock.stubFor(post(urlEqualTo("/links"))
                .willReturn(aResponse()
                        .withStatus(409)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    {
                      "description": "Ссылка уже отслеживается",
                      "code": "409",
                      "exceptionName": "ScrapperServiceException",
                      "exceptionMessage": "Ссылка: https://github.com/user/repo уже отслеживается",
                      "stacktrace": []
                    }
                """)));

        telegramMock.stubFor(post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "/track"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "https://github.com/user/repo"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "да"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "java"));

        scrapperMock.verify(
                1,
                postRequestedFor(urlEqualTo("/links"))
                        .withRequestBody(matchingJsonPath("$.link", equalTo("https://github.com/user/repo"))));

        String expectedText = encodeMessage(messageService.get(MessageKey.LINK_ALREADY_TRACK));

        telegramMock.verify(
                1,
                postRequestedFor(urlPathMatching("/bot.*/sendMessage"))
                        .withRequestBody(containing("chat_id=" + CHAT_ID))
                        .withRequestBody(containing("text=" + expectedText)));
    }

    @Test
    void shouldReturnListOfTrackedLinksWhenUserHasSubscriptions() {
        scrapperMock.stubFor(get(urlEqualTo("/links"))
                .withHeader("Tg-Chat-Id", equalTo(String.valueOf(CHAT_ID)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    {
                      "links": [
                        {
                          "id": 1,
                          "url": "https://github.com/user/backend-project",
                          "tags": ["java", "spring"]
                        },
                        {
                          "id": 2,
                          "url": "https://stackoverflow.com/questions/123456",
                          "tags": ["hibernate"]
                        }
                      ],
                      "size": 2
                    }
                """)));

        telegramMock.stubFor(post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "/list"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "нет"));

        scrapperMock.verify(
                1, getRequestedFor(urlEqualTo("/links")).withHeader("Tg-Chat-Id", equalTo(String.valueOf(CHAT_ID))));

        telegramMock.verify(
                1,
                postRequestedFor(urlPathMatching("/bot.*/sendMessage"))
                        .withRequestBody(containing("chat_id=" + CHAT_ID))
                        .withRequestBody(containing(encodeMessage("https://github.com/user/backend-project")))
                        .withRequestBody(containing(encodeMessage("https://stackoverflow.com/questions/123456"))));
    }

    @Test
    void shouldReturnEmptyMessageWhenUserHasNoTrackedLinks() {
        scrapperMock.stubFor(get(urlEqualTo("/links"))
                .withHeader("Tg-Chat-Id", equalTo(String.valueOf(CHAT_ID)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    {
                      "links": [],
                      "size": 0
                    }
                """)));

        telegramMock.stubFor(post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "/list"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "нет"));

        scrapperMock.verify(
                1, getRequestedFor(urlEqualTo("/links")).withHeader("Tg-Chat-Id", equalTo(String.valueOf(CHAT_ID))));

        String expectedText = encodeMessage("Отслеживаемые ссылки отсутствуют.");

        telegramMock.verify(
                1,
                postRequestedFor(urlPathMatching("/bot.*/sendMessage"))
                        .withRequestBody(containing("chat_id=" + CHAT_ID))
                        .withRequestBody(containing("text=" + expectedText)));
    }

    @Test
    void shouldReturnListOfLinksFilteredByTagWhenUserHasSubscriptionsWithTag() {
        scrapperMock.stubFor(get(urlEqualTo("/links"))
                .withHeader("Tg-Chat-Id", equalTo(String.valueOf(CHAT_ID)))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    {
                      "links": [
                        {
                          "id": 1,
                          "url": "https://github.com/user/spring-boot-project",
                          "tags": ["java", "spring"]
                        },
                        {
                          "id": 3,
                          "url": "https://habr.com/ru/articles/123456",
                          "tags": ["java", "backend"]
                        }
                      ],
                      "size": 2
                    }
                """)));

        telegramMock.stubFor(post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "/list"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "да"));
        dispatcherHandler.handleUpdate(fakeUpdate(CHAT_ID, "backend"));

        scrapperMock.verify(
                1,
                getRequestedFor(urlPathMatching("/links")).withHeader("Tg-Chat-Id", equalTo(String.valueOf(CHAT_ID))));

        telegramMock.verify(
                1,
                postRequestedFor(urlPathMatching("/bot.*/sendMessage"))
                        .withRequestBody(containing("chat_id=" + CHAT_ID))
                        .withRequestBody(notContaining(encodeMessage("https://github.com/user/spring-boot-project")))
                        .withRequestBody(containing(encodeMessage("https://habr.com/ru/articles/123456"))));
    }

    private Update fakeUpdate(Long chatId, String text) {
        return BotUtils.parseUpdate("""
            {
              "update_id": 99999,
              "message": {
                "message_id": 1,
                "from": {"id": %d, "is_bot": false, "first_name": "TestUser"},
                "chat": {"id": %d, "type": "private"},
                "text": "%s"
              }
            }
            """.formatted(chatId, chatId, text));
    }

    private String encodeMessage(String message) {
        return URLEncoder.encode(message, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
