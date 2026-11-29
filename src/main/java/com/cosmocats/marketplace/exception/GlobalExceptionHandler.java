package com.cosmocats.marketplace.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.security.access.AccessDeniedException;

import java.net.URI;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String ERROR_BASE = "https://cosmo-cats.market/errors/";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex,
                                          HttpServletRequest request) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> "Field '" + e.getField() + "' " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));

        return problem(HttpStatus.BAD_REQUEST, "validation", "Validation failed",
                detail, request);
    }

    // Фікс 1: page/size (Spring 6.1+ може кидати будь-який із двох винятків)
    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail handleConstraintViolation(ConstraintViolationException ex,
                                                   HttpServletRequest request) {
        String detail = ex.getConstraintViolations().stream()
                .map(v -> {
                    String path = v.getPropertyPath().toString();
                    String name = path.substring(path.lastIndexOf('.') + 1);
                    return "Parameter '" + name + "' " + v.getMessage();
                })
                .collect(Collectors.joining("; "));

        return problem(HttpStatus.BAD_REQUEST, "validation", "Validation failed",
                detail, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ProblemDetail handleMethodValidation(HandlerMethodValidationException ex,
                                                HttpServletRequest request) {
        String detail = ex.getParameterValidationResults().stream()
                .flatMap(r -> r.getResolvableErrors().stream()
                        .map(e -> "Parameter '" + r.getMethodParameter().getParameterName()
                                + "' " + e.getDefaultMessage()))
                .collect(Collectors.joining("; "));

        return problem(HttpStatus.BAD_REQUEST, "validation", "Validation failed",
                detail, request);
    }

    // Фікс 2: битий JSON — це помилка клієнта, а не сервера
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex,
                                          HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "malformed-request", "Malformed request body",
                "Request body is missing or is not valid JSON", request);
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleNotFound(ProductNotFoundException ex,
                                        HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "not-found", "Product not found",
                ex.getMessage(), request);
    }

    // Фікс 2: тепер помилка логується разом зі stack trace
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error on {}", request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal", "Internal server error",
                "An unexpected error occurred", request);
    }

    @ExceptionHandler(CategoryNotFoundException.class)
    public ProblemDetail handleCategoryNotFound(CategoryNotFoundException ex,
                                                HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "not-found", "Category not found",
                ex.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return problem(HttpStatus.FORBIDDEN, "forbidden", "Access denied",
                "You do not have permission to perform this action", request);
    }

    private ProblemDetail problem(HttpStatus status, String slug, String title,
                                  String detail, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setType(URI.create(ERROR_BASE + slug));
        pd.setTitle(title);
        pd.setInstance(URI.create(request.getRequestURI()));
        return pd;
    }
}