package Zedd.movie.models.theater;

import Zedd.movie.common.BaseEntity;
import Zedd.movie.models.seat.Seat;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Table(name = "theaters")
public class Theater extends BaseEntity {

  @Column(nullable = false)
  private String name;      // "HOLLYWOOD XXI"

  @Column(nullable = false)
  private String location;

  @Column(nullable = false)
  private Integer totalRows;

  @Column(nullable = false)
  private Integer totalColumns;

  @Column(nullable = false)
  private Boolean isActive = true;

  @OneToMany(mappedBy = "theater",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  private List<Seat> seats;

}
