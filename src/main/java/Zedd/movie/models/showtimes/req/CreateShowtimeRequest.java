package Zedd.movie.models.showtimes.req;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateShowtimeRequest {

  @NotNull(message = "Movie ID is required")
  private Long movieId;

  @NotNull(message = "Theater ID is required")
  private Long theaterId;

  @NotNull(message = "Start time is required")
  private LocalDateTime startTime;

  @NotNull(message = "End time is required")
  private LocalDateTime endTime;

  @NotNull(message = "Base price is required")
  @Positive(message = "Base price must be greater than 0")
  private BigDecimal basePrice;
}