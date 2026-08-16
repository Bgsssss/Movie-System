package Zedd.movie.models.reservation.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeatEvent {

  private String event;
  private Long showtimeId;
  private List<Long> seatIds;
}
