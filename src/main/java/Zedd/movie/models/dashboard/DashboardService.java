package Zedd.movie.models.dashboard;

import Zedd.movie.enums.DashboardRange;
import Zedd.movie.models.dashboard.res.DashboardSummaryResponse;

import java.time.LocalDate;

public interface DashboardService {
  DashboardSummaryResponse getSummary(DashboardRange range, LocalDate startDate, LocalDate endDate);
}
