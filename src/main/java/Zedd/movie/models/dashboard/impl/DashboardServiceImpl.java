package Zedd.movie.models.dashboard.impl;

import Zedd.movie.enums.DashboardRange;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.dashboard.DashboardService;
import Zedd.movie.models.dashboard.res.*;
import Zedd.movie.models.payment.PaymentRepository;
import Zedd.movie.models.reservation.ReservationRepository;
import Zedd.movie.models.reservation.res.ReservationStatusCountResponse;
import Zedd.movie.models.showtimes.ShowtimeRepository;
import Zedd.movie.models.theater.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

  private final PaymentRepository paymentRepository;
  private final ReservationRepository reservationRepository;
  private final TheaterRepository theaterRepository;
  private final ShowtimeRepository showtimeRepository;
  @Override
  @Transactional(readOnly = true)
  public DashboardSummaryResponse getSummary(DashboardRange range, LocalDate startDate, LocalDate endDate) {

    LocalDate[] resolved = resolveRange(range, startDate, endDate);
    LocalDateTime start = resolved[0].atStartOfDay();
    LocalDateTime end = resolved[1].plusDays(1).atStartOfDay();

    Map<String, Long> reservationsByStatus = reservationRepository.countByStatus(start, end).stream()
        .collect(Collectors.toMap(
            r -> r.getStatus().name(),
            ReservationStatusCountResponse::getCount
        ));

    return DashboardSummaryResponse.builder()
        .totalRevenue(paymentRepository.getTotalRevenue(start, end))
        .totalTransactions(paymentRepository.countSuccessfulPayments(start, end))
        .reservationsByStatus(reservationsByStatus)
        .topMovies(reservationRepository.getTopMovies(start, end).stream().limit(10).toList())
        .occupancyByTheater(theaterRepository.getOccupancyByTheater(start, end))
        .revenueGraph(getDailyRevenue(start, end))
        .build();
  }

  @Override
  public List<UpcomingShowResponse> getUpcomingShows(DashboardRange range, LocalDate startDate, LocalDate endDate) {
    LocalDate[] resolved = resolveRange(range, startDate, endDate);
    LocalDateTime start = resolved[0].atStartOfDay();
    LocalDateTime end = resolved[1].plusDays(1).atStartOfDay();

    return showtimeRepository.getUpcomingShowsOccupancy(start, end);
  }

  private LocalDate[] resolveRange(DashboardRange range, LocalDate startDate, LocalDate endDate) {
    LocalDate today = LocalDate.now();

    return switch (range) {
      case TODAY -> new LocalDate[]{
          today,
          today
      };
      case THIS_WEEK -> new LocalDate[]{
          today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
          today
      };
      case THIS_MONTH -> new LocalDate[]{
          today.withDayOfMonth(1),
          today
      };
      case CUSTOM -> {
        if (Objects.isNull(startDate) || Objects.isNull(endDate) || startDate.isAfter(endDate)) {
          throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }
        yield new LocalDate[]{startDate, endDate};
      }
    };
  }

  private List<DailyRevenueResponse> getDailyRevenue(LocalDateTime start, LocalDateTime end) {
    return paymentRepository.getDailyRevenue(start, end).stream()
        .map(row -> DailyRevenueResponse.builder()
            .date((LocalDate) row[0])
            .revenue((BigDecimal) row[1])
            .build())
        .toList();
  }
}