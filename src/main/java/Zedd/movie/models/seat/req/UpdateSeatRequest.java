package Zedd.movie.models.seat.req;

import Zedd.movie.enums.SeatType;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateSeatRequest {

  private String rowLabel;

  @Positive(message = "Column number must be greater than 0")
  private Integer columnNumber;

  private SeatType seatType;

  @Positive(message = "Price modifier must be greater than 0")
  private BigDecimal priceModifier;
}