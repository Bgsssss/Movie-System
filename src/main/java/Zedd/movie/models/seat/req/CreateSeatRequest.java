package Zedd.movie.models.seat.req;

import Zedd.movie.enums.SeatType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateSeatRequest {

  @NotBlank(message = "Row label is required")
  private String rowLabel;

  @NotNull(message = "Column number is required")
  @Positive(message = "Column number must be greater than 0")
  private Integer columnNumber;

  @NotNull(message = "Seat type is required")
  private SeatType seatType;

  @NotNull(message = "Price modifier is required")
  @Positive(message = "Price modifier must be greater than 0")
  private BigDecimal priceModifier;
}
