package Zedd.movie.models.dashboard.impl;

import Zedd.movie.enums.DashboardRange;
import Zedd.movie.exception.BusinessException;
import Zedd.movie.exception.ErrorCode;
import Zedd.movie.models.dashboard.DashboardService;
import Zedd.movie.models.dashboard.res.*;
import Zedd.movie.models.payment.PaymentRepository;
import Zedd.movie.models.reservation.ReservationRepository;
import Zedd.movie.models.showtimes.ShowtimeRepository;
import Zedd.movie.models.theater.TheaterRespository;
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
  private final TheaterRespository theaterRespository;
  @Override
  @Transactional(readOnly = true)
  public DashboardSummaryResponse getSummary(DashboardRange range, LocalDate startDate, LocalDate endDate) {

    LocalDate[] resolved = resolveRange(range, startDate, endDate);
    LocalDateTime start = resolved[0].atStartOfDay();
    LocalDateTime end = resolved[1].plusDays(1).atStartOfDay();

    return DashboardSummaryResponse.builder()
        .totalRevenue(paymentRepository.getTotalRevenue(start, end))
        .totalTransactions(paymentRepository.countSuccessfulPayments(start, end))
        .reservationsByStatus(getReservationsByStatus(start, end))
        .topMovies(getTopMovies(start, end))
        .occupancyByTheater(getOccupancyByTheater(start, end))
        .revenueGraph(getDailyRevenue(start, end))
        .build();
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

  private Map<String, Long> getReservationsByStatus(LocalDateTime start, LocalDateTime end) {
    List<Object[]> raw = reservationRepository.countByStatus(start, end);
    return raw.stream().collect(Collectors.toMap(
        row -> row[0].toString(),
        row -> (Long) row[1]
    ));
  }

  private List<TopMovieResponse> getTopMovies(LocalDateTime start, LocalDateTime end) {
    return reservationRepository.getTopMovies(start, end).stream()
        .map(row -> TopMovieResponse.builder()
            .movieId((Long) row[0])
            .title((String) row[1])
            .totalSeatsSold((Long) row[2])
            .build())
        .limit(10)
        .toList();
  }

  private List<TheaterOccupancyResponse> getOccupancyByTheater(LocalDateTime start, LocalDateTime end) {
    return theaterRespository.getOccupancyByTheater(start, end).stream()
        .map(row -> {
          long totalSeats = (Long) row[2];
          long soldSeats = (Long) row[3];
          double rate = totalSeats == 0 ? 0.0 : (soldSeats * 100.0 / totalSeats);

          return TheaterOccupancyResponse.builder()
              .theaterId((Long) row[0])
              .theaterName((String) row[1])
              .totalSeatsAvailable(totalSeats)
              .totalSeatsSold(soldSeats)
              .occupancyRate(Math.round(rate * 100.0) / 100.0)
              .build();
        })
        .toList();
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