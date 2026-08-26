package Zedd.movie.models.dashboard.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopMovieResponse {
  private Long movieId;
  private String title;
  private long totalSeatsSold;
}