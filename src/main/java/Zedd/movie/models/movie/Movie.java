package Zedd.movie.models.movie;


import Zedd.movie.common.BaseEntity;
import Zedd.movie.enums.MovieGenre;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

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

  private String name;

  private String description;

  @Enumerated(EnumType.STRING)
  private List<MovieGenre> genres;

  private Integer movieLength;

  private String movieLanguage;

  private LocalDate releaseDate;


}
