package work.ivanov.reservation.reservations.availability;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import work.ivanov.reservation.reservations.ReservationRepository;
import work.ivanov.reservation.reservations.ReservationStatus;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationAvailabilityService {

    private final Logger logger = LoggerFactory.getLogger(ReservationAvailabilityService.class);
    private final ReservationRepository reservationRepository;

    public ReservationAvailabilityService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public boolean isReservationAvailable(
            Long roomId,
            LocalDate startDate,
            LocalDate endDate
    ) {

        if(!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("End date should be after start date");
        }

        List<Long> conflictReservationIds = reservationRepository.findConflictReservationIds(
                roomId,
                startDate,
                endDate,
                ReservationStatus.APPROVED);

        if(conflictReservationIds.isEmpty()) {
            return true;
        }

        logger.info("Reservation with id {} has conflict reservations={}", roomId, conflictReservationIds);
        return false;
    }
}
