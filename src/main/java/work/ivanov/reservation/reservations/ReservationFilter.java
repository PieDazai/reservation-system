package work.ivanov.reservation.reservations;

public record ReservationFilter(
        Long roomId,
        Long userId,
        Integer pageSize,
        Integer pageNumber
) {
}
