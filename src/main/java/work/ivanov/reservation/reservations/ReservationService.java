package work.ivanov.reservation.reservations;

import jakarta.persistence.EntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import work.ivanov.reservation.reservations.availability.ReservationAvailabilityService;

import java.util.*;

@Service
public class ReservationService {

    private final ReservationAvailabilityService availabilityService;
    private final Logger log = LoggerFactory.getLogger(ReservationService.class);
    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;


    public ReservationService(ReservationAvailabilityService availabilityService, ReservationRepository reservationRepository, ReservationMapper reservationMapper) {
        this.availabilityService = availabilityService;
        this.reservationRepository = reservationRepository;
        this.reservationMapper = reservationMapper;
    }


    @Cacheable(
            value = "reservation",
            key = "#id")
    public Reservation getReservationById(Long id) {
        ReservationEntity reservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation with id " + id + " not found"
                ));

        return reservationMapper.toDomain(reservationEntity);
    }

    @Cacheable(
            value = "reservation-dto-all",
            key = "{ #filter.roomId(), #filter.userId(), " +
                    "#filter.pageNumber(), #filter.pageSize() }")
    public List<Reservation> searchAllByFilter(
            ReservationFilter filter
    ) {

        int pageSize = filter.pageSize() != null ? filter.pageSize() : 10;
        int pageNumber = filter.pageNumber() != null ? filter.pageNumber() : 0;

        var pageable = Pageable
                .ofSize(pageSize)
                .withPage(pageNumber);

        List<ReservationEntity> reservations = reservationRepository.searchAllByFilter(
                filter.roomId(),
                filter.userId(),
                pageable
        );

        return reservations.stream()
                .map(reservationMapper::toDomain).toList();
    }

    public Reservation createReservation(Reservation reservation) {
        if(reservation.status() != null) {
            throw new IllegalArgumentException("Status should be empty");
        }

        if(!reservation.endDate().isAfter(reservation.startDate())) {
            throw new IllegalArgumentException("End date should be after start date");
        }

        var reservationToSave = reservationMapper.toEntity(reservation);
        reservationToSave.setStatus(ReservationStatus.PENDING);

        var savedEntity = reservationRepository.save(reservationToSave);

        return reservationMapper.toDomain(savedEntity);
    }

    @Transactional
    public void cancelReservation(Long id) {

        var foundReservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation with id not found: " + id
                ));

        if(!foundReservationEntity.getStatus().equals(ReservationStatus.PENDING)) {
            throw new IllegalArgumentException("Reservation with id " + id + " is cancelled or approved ");
        }

        reservationRepository.setStatus(id, ReservationStatus.CANCELLED);
        log.info("Reservation with id {} has been cancelled", id);
    }

    @CacheEvict(
            value = "reservation",
            key = "#id"
    )
    public Reservation updateReservation(Long id, Reservation reservation) {
        var foundReservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation with id not found: " + id
                ));

        if(foundReservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Reservation with no correct status");
        }

        if(!reservation.endDate().isAfter(reservation.startDate())) {
            throw new IllegalArgumentException("End date should be after start date");
        }

        var reservationToSave = reservationMapper.toEntity(reservation);
        reservationToSave.setId(id);
        reservationToSave.setStatus(ReservationStatus.PENDING);

        var updatedReservation = reservationRepository.save(reservationToSave);

        return reservationMapper.toDomain(updatedReservation);
    }

    @CacheEvict(
            value = "reservation",
            key = "#id"
    )
    public Reservation approveReservation(Long id) {

        var foundReservationEntity = reservationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reservation with id not found: " + id
                ));

        if(foundReservationEntity.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Reservation yet approved");
        }

        boolean isAvailableToApprove = availabilityService.isReservationAvailable(
                foundReservationEntity.getRoomId(),
                foundReservationEntity.getStartDate(),
                foundReservationEntity.getEndDate()
        );

        if(!isAvailableToApprove) {
            throw new IllegalStateException("Reservation is conflict");
        }

        foundReservationEntity.setStatus(ReservationStatus.APPROVED);

        reservationRepository.save(foundReservationEntity);
        return reservationMapper.toDomain(foundReservationEntity);
    }

}
