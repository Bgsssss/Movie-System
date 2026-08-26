package Zedd.movie.models.dashboard;

import Zedd.movie.enums.DashboardRange;
import Zedd.movie.models.dashboard.res.DashboardSummaryResponse;
import Zedd.movie.models.dashboard.res.UpcomingShowResponse;

import java.time.LocalDate;
import java.util.List;

public interface DashboardService {
  DashboardSummaryResponse getSummary(DashboardRange range, LocalDate startDate, LocalDate endDate);
  List<UpcomingShowResponse> getUpcomingShows(DashboardRange range, LocalDate startDate, LocalDate endDate);

}
