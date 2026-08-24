package Zedd.movie.models.showtimes;

import Zedd.movie.enums.ShowtimeStatus;
import Zedd.movie.models.dashboard.res.UpcomingShowResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ShowtimeRepository extends JpaRepository<Showtime, Long> {

  @Query("""
      SELECT COUNT(s) > 0
      FROM Showtime s
      WHERE s.theater.id = :theaterId
        AND s.status <> :cancelledStatus
        AND (:showtimeId IS NULL OR s.id <> :showtimeId)
        AND s.startTime < :endTime
        AND s.endTime > :startTime
      """)
  boolean existsScheduleConflict(
      @Param("theaterId") Long theaterId,
      @Param("startTime") LocalDateTime startTime,
      @Param("endTime") LocalDateTime endTime,
      @Param("showtimeId") Long showtimeId,
      @Param("cancelledStatus") ShowtimeStatus cancelledStatus
  );

  List<Showtime> findAllByMovieId(Long movieId);

  List<Showtime> findAllByTheaterId(Long theaterId);

  List<Showtime> findAllByMovieIdAndStartTimeBetween(Long movieId, LocalDateTime start, LocalDateTime end);

  //List<Showtime> findAllByStartTimeBetween(LocalDateTime start, LocalDateTime end);

  // tambahkan method ini ke interface ShowtimeRepository yang sudah ada

  @Query("""
    SELECT new Zedd.movie.models.dashboard.res.UpcomingShowResponse(
        s.id, s.startTime, s.endTime, m.title, t.name,
        COUNT(DISTINCT seat.id), COUNT(rs)
    )
    FROM Showtime s
    JOIN s.movie m
    JOIN s.theater t
    JOIN Seat seat ON seat.theater.id = t.id
    LEFT JOIN ReservationSeat rs ON rs.seat.id = seat.id
        AND rs.reservation.showtime.id = s.id
        AND rs.reservation.reservationStatus = 'CONFIRMED'
    WHERE s.startTime BETWEEN :start AND :end
        AND s.status != 'CANCELLED'
    GROUP BY s.id, s.startTime, s.endTime, m.title, t.name
    ORDER BY s.startTime
""")
  List<UpcomingShowResponse> getUpcomingShowsOccupancy(
      @Param("start") LocalDateTime start,
      @Param("end") LocalDateTime end
  );
}
