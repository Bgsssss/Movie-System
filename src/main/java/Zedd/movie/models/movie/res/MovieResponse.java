package Zedd.movie.models.movie.res;

import Zedd.movie.enums.MovieGenre;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovieResponse {

  private Long id;
  private String title;
  private String description;
  private Integer durationMinutes;
  private List<MovieGenre> genres;
  private Boolean isActive;
  private String language;
  private String posterUrl;
  private BigDecimal rating;
  private LocalDateTime createdDate;
  private LocalDateTime lastModifiedDate;
}
