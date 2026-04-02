package backend.academy.linktracker.scrapper;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import backend.academy.linktracker.scrapper.repository.ChatRepository;
import backend.academy.linktracker.scrapper.repository.LinkRepository;
import backend.academy.linktracker.scrapper.repository.SubscribeRepository;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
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
@AutoConfigureMockMvc
class ScrapperContractTest {
    @InjectWireMock("github")
    private WireMockServer githubMock;

    @InjectWireMock("stackoverflow")
    private WireMockServer stackoverflowMock;

    @InjectWireMock("bot")
    private WireMockServer botMock;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private SubscribeRepository subscribeRepository;

    @Autowired
    private ChatRepository chatRepository;

    @AfterEach
    void clean() {
        subscribeRepository.deleteAll();
        linkRepository.deleteAll();
        chatRepository.deleteAll();
    }

    @Test
    void shouldRegisterChatAddLinkAndGetLinks() throws Exception {
        botMock.stubFor(WireMock.post(WireMock.anyUrl())
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        githubMock.stubFor(WireMock.get(urlPathMatching("/repos/user/repo/events"))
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

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        String addLinkBody = """
            {
              "link": "https://github.com/user/repo",
              "tags": []
            }
            """;

        mockMvc.perform(post("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "1")
                        .content(addLinkBody))
                .andExpect(status().isOk());

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "1")).andExpect(status().isOk());
    }

    @Test
    void shouldRegisterChatAddLinkDeleteLinkAndGetEmptyLinks() throws Exception {
        botMock.stubFor(WireMock.post(WireMock.anyUrl())
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        githubMock.stubFor(WireMock.get(urlPathMatching("/repos/user/repo/events"))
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

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        String addLinkBody = """
        {
          "link": "https://github.com/user/repo",
          "tags": []
        }
        """;

        mockMvc.perform(post("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "1")
                        .content(addLinkBody))
                .andExpect(status().isOk());

        String removeLinkBody = """
        {
          "link": "https://github.com/user/repo"
        }
        """;

        mockMvc.perform(delete("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "1")
                        .content(removeLinkBody))
                .andExpect(status().isOk());

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(0))
                .andExpect(jsonPath("$.links").isEmpty());
    }

    @Test
    void shouldReturn404WhenDeletingLinkFromNonExistentChat() throws Exception {
        botMock.stubFor(WireMock.post(WireMock.anyUrl())
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        githubMock.stubFor(WireMock.get(urlPathMatching("/repos/user/repo/events"))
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

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        String addLinkBody = """
        {
          "link": "https://github.com/user/repo",
          "tags": []
        }
        """;

        mockMvc.perform(post("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "1")
                        .content(addLinkBody))
                .andExpect(status().isOk());

        String removeLinkBody = """
        {
          "link": "https://github.com/user/repo"
        }
        """;

        mockMvc.perform(delete("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "999")
                        .content(removeLinkBody))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/links").header("Tg-Chat-Id", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.links[0].url").value("https://github.com/user/repo"));
    }

    @Test
    void shouldReturn404WhenAddingLinkToNonExistentChat() throws Exception {
        botMock.stubFor(WireMock.post(WireMock.anyUrl())
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        String addLinkBody = """
        {
          "link": "https://github.com/user/repo",
          "tags": []
        }
        """;

        mockMvc.perform(post("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "2")
                        .content(addLinkBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenAddingLinkToDeletedChat() throws Exception {
        botMock.stubFor(WireMock.post(WireMock.anyUrl())
                .willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json")));

        mockMvc.perform(post("/tg-chat/1")).andExpect(status().isOk());

        mockMvc.perform(delete("/tg-chat/1")).andExpect(status().isOk());

        String addLinkBody = """
        {
          "link": "https://github.com/user/repo",
          "tags": []
        }
        """;

        mockMvc.perform(post("/links")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .header("Tg-Chat-Id", "1")
                        .content(addLinkBody))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn404WhenDeletingNonExistentChat() throws Exception {
        mockMvc.perform(delete("/tg-chat/1")).andExpect(status().isNotFound());
    }
}
