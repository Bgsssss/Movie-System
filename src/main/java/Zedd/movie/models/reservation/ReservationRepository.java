package Zedd.movie.models.reservation;

import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.models.dashboard.res.TopMovieResponse;
import Zedd.movie.models.reservation.res.ReservationStatusCountResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

  Page<Reservation> findAllByUserId(Long userId, Pageable pageable);

  List<Reservation> findAllByReservationStatusAndExpiresAtBefore(
      ReservationStatus status, LocalDateTime dateTime
  );

  @Query("""
    SELECT r FROM Reservation r
    WHERE (:userId IS NULL OR r.user.id = :userId)
    AND (:status IS NULL OR r.reservationStatus = :status)
""")
  Page<Reservation> findAllForAdmin(
      @Param("userId") Long userId,
      @Param("status") ReservationStatus status,
      Pageable pageable
  );

  @Query("""
      SELECT rs.seat.id
      FROM Reservation r
      JOIN r.reservationSeats rs
      WHERE r.showtime.id = :showtimeId
        AND rs.seat.id IN :seatIds
        AND r.reservationStatus IN :statuses
      """)
  List<Long> findReservedSeatIds(
      @Param("showtimeId") Long showtimeId,
      @Param("seatIds") List<Long> seatIds,
      @Param("statuses") List<ReservationStatus> statuses
  );

  @Query("""
          SELECT new Zedd.movie.models.reservation.res.ReservationStatusCountResponse(
                r.reservationStatus, COUNT(r)
          )
          FROM Reservation r
          WHERE r.createdAt BETWEEN :start AND :end
          GROUP BY r.reservationStatus
      """)
  List<ReservationStatusCountResponse> countByStatus(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

  @Query("""
      SELECT new Zedd.movie.models.dashboard.res.TopMovieResponse(
                m.id, m.title, COUNT(rs)
            )
            FROM ReservationSeat rs
            JOIN rs.reservation r
            JOIN r.showtime s
            JOIN s.movie m
            WHERE r.reservationStatus = 'CONFIRMED' AND r.createdAt BETWEEN :start AND :end
            GROUP BY m.id, m.title
            ORDER BY COUNT(rs) DESC
      """)
  List<TopMovieResponse> getTopMovies(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}