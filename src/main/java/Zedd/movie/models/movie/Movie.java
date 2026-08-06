package Zedd.movie.models.movie;


import Zedd.movie.common.BaseEntity;
import Zedd.movie.enums.MovieGenre;
import Zedd.movie.models.showtimes.Showtime;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(name = "movies")
public class Movie extends BaseEntity {

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String description;

  private String posterUrl;

  @Column(nullable = false)
  private Integer durationMinutes;

  @Column(nullable = false)
  private String language;

  private BigDecimal rating; // 0.0 - 10.0

  @Column(nullable = false)
  private Boolean isActive = true;

  @JdbcTypeCode(SqlTypes.ARRAY)
  @Column(columnDefinition = "varchar[]")
  private String[] genres;

  @OneToMany(mappedBy = "movie", fetch = FetchType.LAZY)
  private List<Showtime> showtimes;

}
