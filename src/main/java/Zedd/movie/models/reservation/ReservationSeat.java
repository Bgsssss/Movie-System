package Zedd.movie.models.reservation;

import Zedd.movie.models.seat.Seat;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "reservation_seats",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"reservation_id", "seat_id"}
    )
)
public class ReservationSeat {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reservation_id", nullable = false)
  private Reservation reservation;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "seat_id", nullable = false)
  private Seat seat;               // → Row E, Seat 18

  @Column(nullable = false)
  private BigDecimal price;        // basePrice * priceModifier saat dipesan

}
