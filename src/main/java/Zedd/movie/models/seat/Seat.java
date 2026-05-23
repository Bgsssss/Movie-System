package Zedd.movie.models.seat;

import Zedd.movie.enums.SeatType;
import Zedd.movie.models.theater.Theater;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(
    name = "seats",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"theater_id", "row_label", "column_number"}
    )
)
public class Seat {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "theater_id", nullable = false)
  private Theater theater;

  @Column(name = "row_label", nullable = false)
  private String rowLabel;      // "E"  → dari tiket: Row E

  @Column(name = "column_number", nullable = false)
  private Integer columnNumber; // 18   → dari tiket: Seat 18

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private SeatType seatType;    // REGULAR, VIP, COUPLE

  @Column(nullable = false)
  private BigDecimal priceModifier; // REGULAR=1.0, VIP=1.5

}
