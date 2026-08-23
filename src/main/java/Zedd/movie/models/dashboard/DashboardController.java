package Zedd.movie.models.dashboard;

import Zedd.movie.common.WebResponse;
import Zedd.movie.enums.DashboardRange;
import Zedd.movie.models.dashboard.res.DashboardSummaryResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin/dashboard")
@Tag(name = "Dashboard", description = "Dashboard API")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
@RequiredArgsConstructor
public class DashboardController {

  private final DashboardService dashboardService;

  @GetMapping("/summary")
  public WebResponse<DashboardSummaryResponse> getSummary(
      @RequestParam DashboardRange range,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

    DashboardSummaryResponse response = dashboardService.getSummary(range, startDate, endDate);

    return WebResponse.<DashboardSummaryResponse>builder()
        .data(response)
        .build();
  }
}
