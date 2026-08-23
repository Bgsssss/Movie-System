package Zedd.movie.models.showtimes;

import Zedd.movie.enums.ShowtimeStatus;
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
}
