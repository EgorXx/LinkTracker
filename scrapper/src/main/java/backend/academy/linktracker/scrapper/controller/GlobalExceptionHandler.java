package backend.academy.linktracker.scrapper.controller;

import backend.academy.linktracker.scrapper.dto.ApiErrorResponse;
import backend.academy.linktracker.scrapper.exception.ScrapperServiceException;
import jakarta.servlet.http.HttpServletResponse;
import java.util.stream.Stream;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return new ApiErrorResponse(
                "Некорректные параметры запроса",
                HttpStatus.BAD_REQUEST.value() + "",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Stream.of(e.getStackTrace()).map(String::valueOf).toList());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleValidRequest(MethodArgumentTypeMismatchException e) {
        return new ApiErrorResponse(
                "Некорректные параметры запроса",
                HttpStatus.BAD_REQUEST.value() + "",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Stream.of(e.getStackTrace()).map(String::valueOf).toList());
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiErrorResponse handleMissingHeader(MissingRequestHeaderException e) {
        return new ApiErrorResponse(
                "Некорректные параметры запроса",
                HttpStatus.BAD_REQUEST.value() + "",
                e.getClass().getSimpleName(),
                e.getMessage(),
                Stream.of(e.getStackTrace()).map(String::valueOf).toList());
    }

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

    @ExceptionHandler(ScrapperServiceException.class)
    public ApiErrorResponse handleScrapperException(ScrapperServiceException e, HttpServletResponse response) {

        switch (e.getCode()) {
            case "404" -> response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            case "409" -> response.setStatus(HttpServletResponse.SC_CONFLICT);
            case "500" -> response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            default -> response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }

        return new ApiErrorResponse(
                e.getDescription(),
                e.getCode(),
                e.getClass().getSimpleName(),
                e.getMessage(),
                Stream.of(e.getStackTrace()).map(String::valueOf).toList());
    }
}
