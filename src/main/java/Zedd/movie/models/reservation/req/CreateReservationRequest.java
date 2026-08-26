package Zedd.movie.models.reservation.req;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReservationRequest {

  @NotNull(message = "Showtime ID is required")
  private Long showtimeId;

  @NotEmpty(message = "At least one seat is required")
  private List<Long> seatIds;
}
