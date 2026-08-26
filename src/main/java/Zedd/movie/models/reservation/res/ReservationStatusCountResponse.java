package Zedd.movie.models.reservation.res;

import Zedd.movie.enums.ReservationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservationStatusCountResponse {

  private ReservationStatus status;
  private long count;
}
