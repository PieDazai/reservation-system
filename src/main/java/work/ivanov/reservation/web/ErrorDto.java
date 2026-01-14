package work.ivanov.reservation.web;

import java.time.LocalDateTime;

public record ErrorDto(
        String message,
        String detailMessage,
        LocalDateTime errorTime
) {
}
