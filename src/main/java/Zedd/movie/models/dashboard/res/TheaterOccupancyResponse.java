package Zedd.movie.models.dashboard.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheaterOccupancyResponse {
  private Long theaterId;
  private String theaterName;
  private long totalSeatsAvailable;
  private long totalSeatsSold;
  private double occupancyRate; // persentase, 0-100
}
