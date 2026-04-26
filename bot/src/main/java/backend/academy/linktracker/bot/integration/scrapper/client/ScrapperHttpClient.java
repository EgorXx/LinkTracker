package backend.academy.linktracker.bot.integration.scrapper.client;

import backend.academy.linktracker.bot.entity.LogKey;
import backend.academy.linktracker.bot.integration.scrapper.dto.AddLinkRequest;
import backend.academy.linktracker.bot.integration.scrapper.dto.ApiErrorResponse;
import backend.academy.linktracker.bot.integration.scrapper.dto.LinkResponse;
import backend.academy.linktracker.bot.integration.scrapper.dto.ListLinksResponse;
import backend.academy.linktracker.bot.integration.scrapper.dto.RemoveLinkRequest;
import backend.academy.linktracker.bot.integration.scrapper.exception.ScrapperException;
import backend.academy.linktracker.bot.integration.scrapper.properties.ScrapperProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class ScrapperHttpClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public ScrapperHttpClient(
            RestClient.Builder restBuilder, ScrapperProperties scrapperProperties, ObjectMapper objectMapper) {
        this.restClient = restBuilder.baseUrl(scrapperProperties.getBaseUrl()).build();
        this.objectMapper = objectMapper;
    }

    public void registerChat(Long chatId) {
        try {
            restClient.post().uri("/tg-chat/{id}", chatId).exchange((request, response) -> {
                if (response.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
                    log.atDebug()
                            .setMessage("Чат успешно зарегистрирован, ")
                            .addKeyValue(LogKey.CHAT_ID, chatId)
                            .log();
                } else {
                    ApiErrorResponse apiErrorResponse = parseApiErrorResponse(response.getBody());

                    log.atWarn()
                            .setMessage("Чат не зарегистрирован, ")
                            .addKeyValue(LogKey.API_ERROR_RESPONSE, apiErrorResponse)
                            .log();

                    throw new ScrapperException(
                            apiErrorResponse.exceptionMessage(),
                            apiErrorResponse.description(),
                            apiErrorResponse.code());
                }

                return null;
            });
        } catch (ScrapperException e) {
            throw e;
        } catch (Exception _) {
            throw new ScrapperException(
                    "Произошла непридвиденная ошибка", "Scrapper недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }

    public void deleteChat(Long chatId) {
        try {
            restClient.delete().uri("/tg-chat/{id}", chatId).exchange((request, response) -> {
                if (response.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
                    log.atDebug()
                            .setMessage("Чат успешно удален, ")
                            .addKeyValue(LogKey.CHAT_ID, chatId)
                            .log();
                } else {
                    ApiErrorResponse apiErrorResponse = parseApiErrorResponse(response.getBody());

                    log.atWarn()
                            .setMessage("Чат не удален, ")
                            .addKeyValue(LogKey.API_ERROR_RESPONSE, apiErrorResponse)
                            .log();

                    throw new ScrapperException(
                            apiErrorResponse.exceptionMessage(),
                            apiErrorResponse.description(),
                            apiErrorResponse.code());
                }

                return null;
            });
        } catch (ScrapperException e) {
            throw e;
        } catch (Exception _) {
            throw new ScrapperException(
                    "Произошла непридвиденная ошибка", "Scrapper недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }

    public List<LinkResponse> getTrackLinks(Long chatId, Optional<String> tag) {
        try {
            return restClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/links")
                            .queryParamIfPresent("tag", tag)
                            .build())
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
                            ListLinksResponse listLinksResponse =
                                    objectMapper.readValue(response.getBody(), ListLinksResponse.class);

                            log.atDebug()
                                    .setMessage("Отслеживаемые ссылки успешно получены, ")
                                    .addKeyValue(LogKey.CHAT_ID, chatId)
                                    .addKeyValue(LogKey.COUNT, listLinksResponse.size())
                                    .addKeyValue(LogKey.LINKS, listLinksResponse.links())
                                    .log();

                            return listLinksResponse.links();
                        } else {
                            ApiErrorResponse apiErrorResponse = parseApiErrorResponse(response.getBody());

                            log.atWarn()
                                    .setMessage("Отслеживаемые ссылки не получены, ")
                                    .addKeyValue(LogKey.API_ERROR_RESPONSE, apiErrorResponse)
                                    .log();

                            throw new ScrapperException(
                                    apiErrorResponse.exceptionMessage(),
                                    apiErrorResponse.description(),
                                    apiErrorResponse.code());
                        }
                    });
        } catch (ScrapperException e) {
            throw e;
        } catch (Exception _) {
            throw new ScrapperException(
                    "Произошла непридвиденная ошибка", "Scrapper недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }

    public LinkResponse addLink(Long chatId, AddLinkRequest addLinkRequest) {
        try {
            return restClient
                    .post()
                    .uri("/links")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .body(addLinkRequest)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
                            LinkResponse linkResponse = objectMapper.readValue(response.getBody(), LinkResponse.class);

                            log.atDebug()
                                    .setMessage("Ссылка успешно добавлена, ")
                                    .addKeyValue(LogKey.CHAT_ID, chatId)
                                    .addKeyValue(LogKey.LINK_ID, linkResponse.id())
                                    .addKeyValue(LogKey.URL, linkResponse.url())
                                    .addKeyValue(LogKey.TAGS, linkResponse.tags())
                                    .log();

                            return linkResponse;
                        } else {
                            ApiErrorResponse apiErrorResponse = parseApiErrorResponse(response.getBody());

                            log.atWarn()
                                    .setMessage("Ссылка не добавлена, ")
                                    .addKeyValue(LogKey.API_ERROR_RESPONSE, apiErrorResponse)
                                    .log();

                            throw new ScrapperException(
                                    apiErrorResponse.exceptionMessage(),
                                    apiErrorResponse.description(),
                                    apiErrorResponse.code());
                        }
                    });
        } catch (ScrapperException e) {
            throw e;
        } catch (Exception _) {
            throw new ScrapperException(
                    "Произошла непридвиденная ошибка", "Scrapper недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }

    public LinkResponse deleteLink(Long chatId, RemoveLinkRequest removeLinkRequest) {
        try {
            return restClient
                    .method(HttpMethod.DELETE)
                    .uri("/links")
                    .header("Tg-Chat-Id", String.valueOf(chatId))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(removeLinkRequest)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
                            LinkResponse linkResponse = objectMapper.readValue(response.getBody(), LinkResponse.class);

                            log.atDebug()
                                    .setMessage("Ссылка успешно удалена, ")
                                    .addKeyValue(LogKey.CHAT_ID, chatId)
                                    .addKeyValue(LogKey.LINK_ID, linkResponse.id())
                                    .addKeyValue(LogKey.URL, linkResponse.url())
                                    .addKeyValue(LogKey.TAGS, linkResponse.tags())
                                    .log();

                            return linkResponse;
                        } else {
                            ApiErrorResponse apiErrorResponse = parseApiErrorResponse(response.getBody());

                            log.atWarn()
                                    .setMessage("Ссылка не удалена, ")
                                    .addKeyValue(LogKey.API_ERROR_RESPONSE, apiErrorResponse)
                                    .log();

                            throw new ScrapperException(
                                    apiErrorResponse.exceptionMessage(),
                                    apiErrorResponse.description(),
                                    apiErrorResponse.code());
                        }
                    });
        } catch (ScrapperException e) {
            throw e;
        } catch (Exception _) {
            throw new ScrapperException(
                    "Произошла непридвиденная ошибка", "Scrapper недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }

    private ApiErrorResponse parseApiErrorResponse(InputStream input) {
        try {
            return objectMapper.readValue(input, ApiErrorResponse.class);
        } catch (IOException _) {
            throw new ScrapperException("Ошибка парсинга", "Не удалось прочитать ответ", "PARSE_ERROR");
        }
    }
}
