package Zedd.movie.models.reservation;

import Zedd.movie.models.reservation.res.ReservationResponse;
import Zedd.movie.models.reservation.res.ReservationSeatResponse;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class ReservationMapper {

  public ReservationResponse toResponse(Reservation reservation) {
    return ReservationResponse.builder()
        .id(reservation.getId())
        .bookingCode(reservation.getBookingCode())
        .userId(reservation.getUser().getId())
        .movieId(
            reservation.getShowtime()
                .getMovie()
                .getId()
        )
        .theaterId(
            reservation.getShowtime()
                .getTheater()
                .getId()
        )
        .showtimeId(reservation.getShowtime().getId())
        .startTime(reservation.getShowtime().getStartTime())
        .endTime(reservation.getShowtime().getEndTime())
        .seats(
            reservation.getReservationSeats()
                .stream()
                .map(this::toSeatResponse)
                .collect(Collectors.toList())
        )
        .totalPrice(reservation.getTotalPrice())
        .reservationStatus(reservation.getReservationStatus())
        .expiresAt(reservation.getExpiresAt())
        .createdAt(reservation.getCreatedAt())
        .build();
  }

  private ReservationSeatResponse toSeatResponse(ReservationSeat reservationSeat) {
    var seat = reservationSeat.getSeat();
    return ReservationSeatResponse.builder()
        .seatId(seat.getId())
        .rowLabel(seat.getRowLabel())
        .columnNumber(seat.getColumnNumber())
        .seatType(seat.getSeatType())
        .price(reservationSeat.getPrice())
        .build();
  }
}