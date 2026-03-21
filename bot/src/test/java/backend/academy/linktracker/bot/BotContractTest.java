package backend.academy.linktracker.bot;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.bot.runner.BotUpdateListenerRunner;
import backend.academy.linktracker.bot.runner.SetBotCommandsRunner;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@EnableWireMock({@ConfigureWireMock(name = "telegram", filesUnderClasspath = "wiremock/telegram")})
@ActiveProfiles("test")
class BotContractTest {
    @InjectWireMock("telegram")
    private WireMockServer telegramMock;

    @MockitoBean
    private SetBotCommandsRunner commandRunner;

    @MockitoBean
    private BotUpdateListenerRunner listenerRunner;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturn200ForValidUpdate() throws Exception {
        telegramMock.stubFor(WireMock.post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        String validJson = """
        {
          "id": 1,
          "url": "https://github.com/user/repo",
          "description": "Новое событие в репозитории",
          "tgChatIds": [123, 456]
        }
        """;

        mockMvc.perform(post("/updates")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(validJson))
                .andExpect(status().isOk());
    }

    @Test
    void shouldReturn400ForInvalidUpdate() throws Exception {
        telegramMock.stubFor(WireMock.post(urlPathMatching("/bot.*/sendMessage"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"ok\": true}")));

        String invalidTypeJson = """
        {
          "id": 1,
          "url": "not-a-uri",
          "description": "error",
          "tgChatIds": "this-should-be-an-array"
        }
        """;

        mockMvc.perform(post("/updates")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(invalidTypeJson))
                .andExpect(status().isBadRequest());
    }
}
