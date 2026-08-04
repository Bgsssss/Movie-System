package Zedd.movie.models.movie.req;

import Zedd.movie.enums.MovieGenre;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateMovieRequest {

  @JsonIgnore
  @NotBlank
  private Long id;

  @NotBlank(message = "Title is required")
  @Size(max = 255, message = "Title must not exceed 255 characters")
  private String title;

  private String description;

  @NotNull(message = "Duration is required")
  @Positive(message = "Duration must be greater than 0")
  private Integer durationMinutes;

  @NotEmpty(message = "At least one genre is required")
  private List<MovieGenre> genres;

  @NotBlank(message = "Language is required")
  private String language;

  private String posterUrl;

  @DecimalMin(value = "0.0", message = "Rating cannot be negative")
  @DecimalMax(value = "10.0", message = "Rating cannot exceed 10.0")
  private BigDecimal rating;

  /**
   * Optional. If omitted on create, defaults to true (active/now-showing).
   * On update, only changes active status if explicitly provided.
   */
  private Boolean isActive;
}
