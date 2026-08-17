package Zedd.movie.models.reservation.res;

import Zedd.movie.enums.ReservationStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationResponse {

  private Long id;

  private String bookingCode;

  private Long userId;

  private Long movieId;

  private Long theaterId;

  private Long showtimeId;

  private LocalDateTime startTime;

  private LocalDateTime endTime;

  private List<ReservationSeatResponse> seats;

  private BigDecimal totalPrice;

  private ReservationStatus reservationStatus;

  private LocalDateTime expiresAt;

  private LocalDateTime createdAt;
}