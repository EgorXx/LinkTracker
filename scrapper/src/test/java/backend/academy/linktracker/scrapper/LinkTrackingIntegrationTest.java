package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.entity.Chat;
import backend.academy.linktracker.scrapper.entity.Link;
import backend.academy.linktracker.scrapper.entity.SubscribeView;
import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import com.github.tomakehurst.wiremock.WireMockServer;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@EnableWireMock({
    @ConfigureWireMock(name = "github", baseUrlProperties = "app.github.baseApiUrl"),
})
public class LinkTrackingIntegrationTest {
    @InjectWireMock("github")
    private WireMockServer githubMock;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private SubscribeRepository subscribeRepository;

    private final Long CHAT_ID = 123L;

    @AfterEach
    void clean() {
        subscribeRepository.deleteAll();
        linkRepository.deleteAll();
        chatRepository.deleteAll();
    }

    @Test
    void shouldSaveLinkToDatabaseWhenUserTracksIt() throws Exception {
        String linkUrl = "https://github.com/user/repo";

        chatRepository.save(new Chat(CHAT_ID));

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

        mockMvc.perform(post("/links")
                        .header("Tg-Chat-Id", CHAT_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                {
                  "link": "%s",
                  "tags": ["java"],
                  "filters": []
                }
                """.formatted(linkUrl)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(linkUrl));

        List<Link> savedLinks = linkRepository.findAll();
        List<SubscribeView> subscribeViews = subscribeRepository.findSubscribeViewsByChatId(CHAT_ID);

        assertThat(subscribeViews).hasSize(1);
        assertThat(subscribeViews.get(0).getUrl()).isEqualTo("https://github.com/user/repo");
        assertThat(savedLinks).hasSize(1);
        assertThat(savedLinks.get(0).getUrl()).isEqualTo(linkUrl);
    }
}
