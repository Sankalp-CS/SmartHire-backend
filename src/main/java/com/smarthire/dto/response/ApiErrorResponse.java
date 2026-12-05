
package com.smarthire.dto.response;

import java.time.Instant;

public record ApiErrorResponse(
        boolean success,
        String message,
        Instant timestamp
) {
    public static ApiErrorResponse error(String message) {
        return new ApiErrorResponse(
                false,
                message,
                Instant.now()
        );
    }
}
