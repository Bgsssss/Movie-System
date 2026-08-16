package Zedd.movie.scheduler;

import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.models.reservation.Reservation;
import Zedd.movie.models.reservation.ReservationRepository;
import Zedd.movie.models.reservation.ReservationSeatLockService;
import Zedd.movie.models.reservation.event.SeatEvent;
import Zedd.movie.models.reservation.event.SeatEventPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationExpirationScheduler {

  private final ReservationRepository reservationRepository;
  private final ReservationSeatLockService seatLockService;
  private final SeatEventPublisher seatEventPublisher;

  @Scheduled(fixedRate = 60000)
  @Transactional
  public void expireReservations() {

    List<Reservation> reservations =
        reservationRepository.findAllByReservationStatusAndExpiresAtBefore(
            ReservationStatus.PENDING,
            LocalDateTime.now()
        );

    for (Reservation reservation : reservations) {

      reservation.setReservationStatus(
          ReservationStatus.EXPIRED
      );

      reservationRepository.save(reservation);

      List<Long> seatIds =
          reservation.getReservationSeats()
              .stream()
              .map(reservationSeat ->
                  reservationSeat.getSeat().getId())
              .toList();

      for (Long seatId : seatIds) {

        seatLockService.unlockSeat(
            reservation.getShowtime().getId(),
            seatId,
            reservation.getUser().getId()
        );
      }

      seatEventPublisher.publish(
          new SeatEvent(
              "SEAT_RELEASED",
              reservation.getShowtime().getId(),
              seatIds
          )
      );

      log.info(
          "Reservation {} expired, seats released",
          reservation.getId()
      );
    }
  }
}
