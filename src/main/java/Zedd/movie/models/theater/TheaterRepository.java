package Zedd.movie.models.theater;

import Zedd.movie.models.dashboard.res.TheaterOccupancyResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TheaterRepository extends JpaRepository<Theater, Long>, JpaSpecificationExecutor<Theater> {

  @Query("""
      SELECT new Zedd.movie.models.dashboard.res.TheaterOccupancyResponse(
              t.id, t.name, COUNT(DISTINCT seat.id), COUNT(rs)
          )
          FROM Theater t
          JOIN Seat seat ON seat.theater.id = t.id
          LEFT JOIN ReservationSeat rs ON rs.seat.id = seat.id
              AND rs.reservation.reservationStatus = 'CONFIRMED'
              AND rs.reservation.createdAt BETWEEN :start AND :end
          GROUP BY t.id, t.name
  """)
  List<TheaterOccupancyResponse> getOccupancyByTheater(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

}
