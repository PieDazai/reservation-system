package work.ivanov.reservation.reservations;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ControllerTest {
    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private ReservationController controller;

    @Test
    void createReservation() {

        Reservation reservation = new Reservation(1L, 2L, 3L, LocalDate.now(), LocalDate.now().plusDays(1), ReservationStatus.PENDING);

        when(reservationService.createReservation(reservation)).thenReturn(reservation);

        Reservation reservation1 = controller.createReservation(reservation);

        assertEquals(reservation1.id(), reservation.id());
        assertNotNull(reservation1);
    }
}
