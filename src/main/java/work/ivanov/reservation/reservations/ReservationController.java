package work.ivanov.reservation.reservations;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final Logger logger = LoggerFactory.getLogger(ReservationController.class);
    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }


    @GetMapping("/{id}")
    public Reservation getReservationById(@PathVariable Long id) {
        logger.info("called getReservationById, id = {}", id);
        return reservationService.getReservationById(id);
    }

    @GetMapping()
    public ResponseEntity<List<Reservation>> getAllReservations(
            @RequestParam(name = "roomId", required = false) Long roomId,
            @RequestParam(name ="userId", required = false) Long userId,
            @RequestParam(name ="pageSize", required = false) Integer pageSize,
            @RequestParam(name ="pageNumber", required = false) Integer pageNumber
    ){
        logger.info("called getAllReservations");

        var filter = new ReservationFilter(userId, roomId, pageSize, pageNumber);
        return ResponseEntity.status(HttpStatus.OK)
                .body(reservationService.searchAllByFilter(filter));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Reservation createReservation(
            @RequestBody @Valid Reservation reservation
    )
    {
        logger.info("called createReservation");
        return reservationService.createReservation(reservation);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> updateReservation(
            @PathVariable Long id,
            @RequestBody @Valid Reservation reservation) {
        logger.info("called updateReservation");
        var updated = reservationService.updateReservation(id, reservation);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelReservation(
            @PathVariable Long id
    ) {
        logger.info("called cancelReservation");
        reservationService.cancelReservation(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Reservation> approveReservation(@PathVariable Long id){
        logger.info("called approveReservation");
        var approved = reservationService.approveReservation(id);
        return ResponseEntity.ok().body(approved);
    }
}
