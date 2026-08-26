package Zedd.movie.models.dashboard.res;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class UpcomingShowResponse {
  private Long showtimeId;
  private LocalDateTime startTime;
  private LocalDateTime endTime;
  private String movieTitle;
  private String theaterName;
  private long totalSeats;
  private long seatsSold;
  @JsonIgnore
  private double occupancyRate;

  public UpcomingShowResponse(Long showtimeId, LocalDateTime startTime, LocalDateTime endTime,
                              String movieTitle, String theaterName, long totalSeats,
                              long seatsSold) {
    this.showtimeId = showtimeId;
    this.startTime = startTime;
    this.endTime = endTime;
    this.movieTitle = movieTitle;
    this.theaterName = theaterName;
    this.totalSeats = totalSeats;
    this.seatsSold = seatsSold;
    this.occupancyRate = totalSeats == 0 ? 0.0
        : Math.round((seatsSold * 100.0 / totalSeats) * 100.0) / 100.0;
  }

  @Builder
  public UpcomingShowResponse(Long showtimeId, LocalDateTime startTime, LocalDateTime endTime, String movieTitle,
                              String theaterName, long totalSeats, long seatsSold, double occupancyRate) {
    this.showtimeId = showtimeId;
    this.startTime = startTime;
    this.endTime = endTime;
    this.movieTitle = movieTitle;
    this.theaterName = theaterName;
    this.totalSeats = totalSeats;
    this.seatsSold = seatsSold;
    this.occupancyRate = occupancyRate;
  }
}
