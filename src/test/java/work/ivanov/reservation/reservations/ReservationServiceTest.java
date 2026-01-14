package work.ivanov.reservation.reservations;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @InjectMocks
    private ReservationService reservationService;
    @Mock
    private ReservationMapper reservationMapper;
    @Mock
    private ReservationRepository reservationRepository;

    @Test
    void getReservationById_ReturnNull() {
        when(reservationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () ->
                reservationService.getReservationById(1L));
    }

    @Test
    void getReservationById_ReturnReservation() {
        // Создаем Entity
        ReservationEntity expectedEntity = new ReservationEntity(
                1L,
                2L,
                3L,
                LocalDate.now(),
                LocalDate.now().plusDays(1),
                ReservationStatus.PENDING
        );

        // Создаем ожидаемый DTO
        Reservation expectedDto = new Reservation(
                1L,
                2L,
                3L,
                LocalDate.now(),
                LocalDate.now().plusDays(1),
                ReservationStatus.PENDING
        );

        // Настраиваем моки
        when(reservationRepository.findById(1L))
                .thenReturn(Optional.of(expectedEntity));

        // Настраиваем mapper для преобразования Entity в DTO
        when(reservationMapper.toDomain(expectedEntity))
                .thenReturn(expectedDto);

        // Вызываем метод сервиса
        Reservation actualReservation = reservationService.getReservationById(1L);

        // Проверяем результаты
        assertNotNull(actualReservation, "Reservation should not be null");
        assertEquals(expectedDto, actualReservation, "Reservations should be equal");

        // Или проверяем отдельные поля
        assertEquals(1L, actualReservation.id(), "ID should match");
        assertEquals(2L, actualReservation.userId(), "User ID should match");
        assertEquals(3L, actualReservation.roomId(), "Room ID should match");
        assertEquals(ReservationStatus.PENDING, actualReservation.status(), "Status should match");
    }

    @Test
    void verifyCreateReservation() {

        Reservation expectedDto = new Reservation(
                null,
                2L,
                3L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                null
        );


        ReservationEntity entityToSave = new ReservationEntity(
                null,
                2L,
                3L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                null
        );

        ReservationEntity savedEntity = new ReservationEntity(
                1L,
                2L,
                3L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );


        Reservation savedDto = new Reservation(
                1L,
                2L,
                3L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3),
                ReservationStatus.PENDING
        );

        when(reservationMapper.toEntity(expectedDto))
                .thenReturn(entityToSave);

        when(reservationRepository.save(entityToSave))
                .thenReturn(savedEntity);

        when(reservationMapper.toDomain(savedEntity))
                .thenReturn(savedDto);

        Reservation result = reservationService.createReservation(expectedDto);

        verify(reservationMapper).toEntity(expectedDto);

        verify(reservationRepository).save(entityToSave);

        verify(reservationMapper).toDomain(savedEntity);

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals(ReservationStatus.PENDING, result.status());
    }
}