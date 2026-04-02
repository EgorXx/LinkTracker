package backend.academy.linktracker.scrapper.integration.bot.client;

import backend.academy.linktracker.scrapper.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.integration.bot.entity.LinkUpdate;
import backend.academy.linktracker.scrapper.integration.bot.exception.BotException;
import backend.academy.linktracker.scrapper.integration.bot.properties.BotProperties;
import backend.academy.linktracker.scrapper.logging.LogKey;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@Slf4j
public class BotHttpClient {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public BotHttpClient(RestClient.Builder restBuilder, BotProperties botProperties, ObjectMapper objectMapper) {
        this.restClient = restBuilder.baseUrl(botProperties.getBaseApiUrl()).build();
        this.objectMapper = objectMapper;
    }

    public void postUpdate(LinkUpdate linkUpdate) {
        try {
            restClient
                    .post()
                    .uri("/updates")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(linkUpdate)
                    .exchange((request, response) -> {
                        if (response.getStatusCode().isSameCodeAs(HttpStatus.OK)) {
                            log.atDebug()
                                    .setMessage("Обновление успешно отправлено")
                                    .addKeyValue(LogKey.LINK_UPDATE, linkUpdate)
                                    .log();
                        } else {
                            ApiErrorResponse apiErrorResponse =
                                    objectMapper.readValue(response.getBody(), ApiErrorResponse.class);

                            log.atWarn()
                                    .setMessage("Обновление не отправлено")
                                    .addKeyValue(LogKey.API_ERROR_RESPONSE, apiErrorResponse)
                                    .log();

                            throw new BotException(
                                    apiErrorResponse.exceptionMessage(),
                                    apiErrorResponse.description(),
                                    apiErrorResponse.code());
                        }

                        return null;
                    });
        } catch (BotException e) {
            throw e;
        } catch (Exception _) {
            throw new BotException(
                    "Произошла непридвиденная ошибка", "Bot недоступен", HttpStatus.INTERNAL_SERVER_ERROR + "");
        }
    }
}
