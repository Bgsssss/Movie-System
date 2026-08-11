package Zedd.movie.models.showtimes.req;

import Zedd.movie.enums.ShowtimeStatus;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateShowtimeRequest {

  private Long movieId;

  private Long theaterId;

  private LocalDateTime startTime;

  private LocalDateTime endTime;

  @Positive(message = "Base price must be greater than 0")
  private BigDecimal basePrice;

  private ShowtimeStatus status;
}