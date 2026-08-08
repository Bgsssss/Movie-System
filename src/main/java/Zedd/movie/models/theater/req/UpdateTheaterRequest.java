package Zedd.movie.models.theater.req;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateTheaterRequest {

  private String name;

  private String location;

  @Positive(message = "Total rows must be greater than 0")
  private Integer totalRows;

  @Positive(message = "Total columns must be greater than 0")
  private Integer totalColumns;

  private Boolean isActive;
}
