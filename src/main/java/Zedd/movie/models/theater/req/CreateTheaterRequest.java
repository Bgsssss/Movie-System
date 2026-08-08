package Zedd.movie.models.theater.req;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateTheaterRequest {

  @NotBlank(message = "Theater name is required")
  private String name;

  @NotBlank(message = "Theater location is required")
  private String location;

  @NotNull(message = "Total row is required")
  @Positive(message = "Total rows must be greater than 0")
  private Integer totalRows;

  @NotNull(message = "Total columns is required")
  @Positive(message = "Total columns must be greater than 0")
  private Integer totalColumns;

  private Boolean isActive;
}
