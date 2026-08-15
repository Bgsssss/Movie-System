package Zedd.movie.models.reservation.res;

import Zedd.movie.enums.SeatType;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationSeatResponse {

  private Long seatId;

  private String rowLabel;

  private Integer columnNumber;

  private SeatType seatType;

  private BigDecimal price;
}