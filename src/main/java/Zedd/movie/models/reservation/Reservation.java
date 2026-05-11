package Zedd.movie.models.reservation;

import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.models.seat.Seat;
import Zedd.movie.models.show.Show;
import Zedd.movie.models.user.User;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "reservations")
public class Reservation {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE)
  private Long id;

  @ManyToOne
  @JoinColumn(name = "user_id")
  private User user;

  @ManyToOne
  @JoinColumn(name = "show_id")
  private Show show;

  @OneToMany(fetch = FetchType.EAGER)
  private List<Seat> seatsReserved;

  private Double amountPaid;

  @Enumerated(EnumType.STRING)
  private ReservationStatus reservationStatus;

  @Column(updatable = false, nullable = false)
  private LocalDateTime createdAt;



}
