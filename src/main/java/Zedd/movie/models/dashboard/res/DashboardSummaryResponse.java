package Zedd.movie.models.dashboard.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardSummaryResponse {
  private BigDecimal totalRevenue;
  private long totalTransactions;
  private Map<String, Long> reservationsByStatus;
  private List<TopMovieResponse> topMovies;
  private List<TheaterOccupancyResponse> occupancyByTheater;
  private List<DailyRevenueResponse> revenueGraph;
}