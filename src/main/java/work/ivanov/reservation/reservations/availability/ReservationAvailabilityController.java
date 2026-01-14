package work.ivanov.reservation.reservations.availability;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reservation/availability")
public class ReservationAvailabilityController {

    private final Logger logger = LoggerFactory.getLogger(ReservationAvailabilityController.class);
    private final ReservationAvailabilityService reservationAvailabilityService;

    public ReservationAvailabilityController(
            ReservationAvailabilityService reservationAvailabilityService
    ) {
        this.reservationAvailabilityService = reservationAvailabilityService;
    }

    @PostMapping("/check")
        public ResponseEntity<CheckAvailabilityResponse> checkAvailability(
            @Valid CheckAvailabilityRequest request
    ){
            logger.info("Called check availability request={}", request);
        boolean reservationAvailable = reservationAvailabilityService.isReservationAvailable(
                request.roomId(),
                request.startDate(),
                request.endDate()
        );
        var message = reservationAvailable
                ? "Reservation is available"
                : "Reservation is not available";

        var status = reservationAvailable
                ? AvailabilityStatus.AVAILABLE
                : AvailabilityStatus.RESERVED;

        return ResponseEntity.status(200)
                .body(new CheckAvailabilityResponse(message, status));
    }
}
