package Zedd.movie.models.seat;

import Zedd.movie.enums.SeatStatus;
import Zedd.movie.models.show.Show;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "seats")
@EntityListeners(AuditingEntityListener.class)
public class Seat {

  @Enumerated(value = EnumType.STRING)
  private SeatStatus status;

  private double price;

  private int number;

  private String area;

  // ADD THIS RELATIONSHIP
  @ManyToOne
  @JoinColumn(name = "show_id")
  private Show show;
}
