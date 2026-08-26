package Zedd.movie.models.seat.res;

import Zedd.movie.enums.SeatType;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatResponse {

  private Long id;

  private Long theaterId;

  private String rowLabel;

  private Integer columnNumber;

  private SeatType seatType;

  private BigDecimal priceModifier;
}