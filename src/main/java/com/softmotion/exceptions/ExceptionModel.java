package com.softmotion.exceptions;

import lombok.Builder;

import java.time.Instant;
@Builder
public record ExceptionModel(
        String shortMessage,
        String detailedMessage,
        Instant timeOfException
) {
}
