package Zedd.movie.models.dashboard.res;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TheaterOccupancyResponse {
  private Long theaterId;
  private String theaterName;
  private long totalSeatsAvailable;
  private long totalSeatsSold;
  private double occupancyRate; // persentase, 0-100

  public TheaterOccupancyResponse(Long theaterId, String theaterName,
                                  long totalSeatsAvailable, long totalSeatsSold) {
    this.theaterId = theaterId;
    this.theaterName = theaterName;
    this.totalSeatsAvailable = totalSeatsAvailable;
    this.totalSeatsSold = totalSeatsSold;
    this.occupancyRate = totalSeatsAvailable == 0 ? 0.0
        : Math.round((totalSeatsSold * 100.0 / totalSeatsAvailable) * 100.0) / 100.0;
  }

  @Builder
  public TheaterOccupancyResponse(Long theaterId, String theaterName,
                                  long totalSeatsAvailable, long totalSeatsSold,
                                  double occupancyRate) {
    this.theaterId = theaterId;
    this.theaterName = theaterName;
    this.totalSeatsAvailable = totalSeatsAvailable;
    this.totalSeatsSold = totalSeatsSold;
    this.occupancyRate = occupancyRate;
  }
}
