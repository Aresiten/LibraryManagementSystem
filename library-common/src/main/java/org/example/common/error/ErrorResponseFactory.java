package org.example.common.error;

import java.time.LocalDateTime;

public final class ErrorResponseFactory {
    private ErrorResponseFactory() {
    }

    public static ErrorResponse of(String message, String errorCode) {
        return ErrorResponse.builder()
                .message(message)
                .errorCode(errorCode)
                .timestamp(LocalDateTime.now())
                .build();
    }
}
