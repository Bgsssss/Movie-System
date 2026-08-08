package Zedd.movie.models.theater.req;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchTheaterRequest {

  private String name;

  private String location;

  private Boolean isActive;

  @NotNull
  private Integer page;

  @NotNull
  private Integer size;
}
