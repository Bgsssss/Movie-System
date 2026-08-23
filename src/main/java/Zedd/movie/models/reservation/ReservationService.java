package Zedd.movie.models.reservation;

import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.models.reservation.req.CreateReservationRequest;
import Zedd.movie.models.reservation.res.ReservationResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReservationService {

  ReservationResponse createReservation(CreateReservationRequest request);
  ReservationResponse getReservation(Long reservationId);
  Page<ReservationResponse> getMyReservations(Pageable pageable);
  void cancelReservation(Long reservationId);
  Page<ReservationResponse> getAllReservations(Long userId, ReservationStatus status, Pageable pageable);
}