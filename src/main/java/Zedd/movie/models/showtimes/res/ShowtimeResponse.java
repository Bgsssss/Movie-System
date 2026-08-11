package Zedd.movie.models.showtimes.res;

import Zedd.movie.enums.ShowtimeStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShowtimeResponse {

  private Long id;

  private Long movieId;

  private Long theaterId;

  private LocalDateTime startTime;

  private LocalDateTime endTime;

  private BigDecimal basePrice;

  private ShowtimeStatus status;

  private LocalDateTime createdDate;

  private LocalDateTime lastModifiedDate;
}