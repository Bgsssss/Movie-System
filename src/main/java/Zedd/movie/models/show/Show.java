package Zedd.movie.models.show;

import Zedd.movie.common.BaseEntity;
import Zedd.movie.models.reservation.Reservation;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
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
@Table(name = "shows")
public class Show extends BaseEntity {


  @OneToMany(mappedBy = "show", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<Reservation> reservations;
}
