package Zedd.movie.models.seat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

  List<Seat> findAllByTheaterId(Long theaterId);

  boolean existsByTheaterIdAndRowLabelAndColumnNumber(
      Long theaterId,
      String rowLabel,
      Integer columnNumber
  );

  boolean existsByTheaterIdAndRowLabelAndColumnNumberAndIdNot(
      Long theaterId,
      String rowLabel,
      Integer columnNumber,
      Long id
  );
}