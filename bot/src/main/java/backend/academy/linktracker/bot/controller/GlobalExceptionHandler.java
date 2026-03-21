package backend.academy.linktracker.bot.controller;

import backend.academy.linktracker.bot.integration.scrapper.dto.ApiErrorResponse;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleInvalidBody(HttpMessageNotReadableException e) {
        return new ApiErrorResponse(
                "Некорректные параметры запроса",
                HttpStatus.BAD_REQUEST.value() + "",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Stream.of(e.getStackTrace()).map(String::valueOf).toList());
    }
}
