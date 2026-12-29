package com.example.fakestore.exception;

import java.util.Objects;
import org.springframework.http.HttpStatus;

public class ExternalApiException extends RuntimeException {

    private final HttpStatus status;

    public ExternalApiException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public HttpStatus getStatus() {
        return status;
    }
}
