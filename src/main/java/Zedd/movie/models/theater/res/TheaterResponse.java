package Zedd.movie.models.theater.res;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TheaterResponse {
  private Long id;

  private String name;

  private String location;

  private Integer totalRows;

  private Integer totalColumns;

  private Boolean isActive;

  private LocalDateTime createdDate;

  private LocalDateTime lastModifiedDate;
}
