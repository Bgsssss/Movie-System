package Zedd.movie.models.showtimes;

import Zedd.movie.common.BaseEntity;
import Zedd.movie.enums.ShowtimeStatus;
import Zedd.movie.models.movie.Movie;
import Zedd.movie.models.theater.Theater;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(name = "showtimes")
public class Showtime extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "movie_id", nullable = false)
  private Movie movie;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "theater_id", nullable = false)
  private Theater theater;

  @Column(nullable = false)
  private LocalDateTime startTime; // "Wed 26-Oct 16:55"

  @Column(nullable = false)
  private LocalDateTime endTime;

  @Column(nullable = false)
  private BigDecimal basePrice;    // harga dasar sebelum modifier

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ShowtimeStatus status;
}
