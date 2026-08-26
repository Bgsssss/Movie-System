package Zedd.movie.models.reservation;

import Zedd.movie.enums.ReservationStatus;
import Zedd.movie.models.showtimes.Showtime;
import Zedd.movie.models.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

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

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "showtime_id", nullable = false)
  private Showtime showtime;           // → "Wed 26-Oct 16:55"

  @OneToMany(mappedBy = "reservation",
      fetch = FetchType.LAZY,
      cascade = CascadeType.ALL,
      orphanRemoval = true)
  private List<ReservationSeat> reservationSeats; // → Row E Seat 18

  @Column(nullable = false)
  private BigDecimal totalPrice;       // → 25.000

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private ReservationStatus reservationStatus; // PENDING, CONFIRMED, CANCELLED, EXPIRED

  @Column(unique = true, nullable = false)
  private String bookingCode;          // → "10520101600111-TRA"

  private LocalDateTime expiresAt;     // +15 menit dari createdAt

  @Column(updatable = false, nullable = false)
  private LocalDateTime createdAt;     // → "2016-10-26 16:36:17"

  @PrePersist
  private void prePersist() {
    this.createdAt   = LocalDateTime.now();
    this.bookingCode = "BK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    this.expiresAt   = LocalDateTime.now().plusMinutes(15);
  }
}
