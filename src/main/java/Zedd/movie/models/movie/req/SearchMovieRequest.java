package Zedd.movie.models.movie.req;

import Zedd.movie.enums.MovieGenre;
import jakarta.validation.constraints.NotNull;
import lombok.*;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SearchMovieRequest {

  private String title;

  private MovieGenre genre;

  private String language;

  private Boolean isActive;

  @NotNull
  private Integer page;

  @NotNull
  private Integer size;
}
