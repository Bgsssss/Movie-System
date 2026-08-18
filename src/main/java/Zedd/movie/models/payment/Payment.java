package Zedd.movie.models.payment;

import Zedd.movie.enums.PaymentStatus;
import Zedd.movie.models.reservation.Reservation;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "payments", indexes = {
    @Index(name = "idx_payment_status", columnList = "paymentStatus")
})
public class Payment {

  @Id
  @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "payment_seq")
  @SequenceGenerator(name = "payment_seq", sequenceName = "payments_seq", allocationSize = 50)
  private Long id;

  @OneToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "reservation_id", nullable = false, unique = true)
  private Reservation reservation;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PaymentStatus paymentStatus;

  @Version
  @Column(nullable = false)
  private Long version;

  @Column(nullable = false, updatable = false, columnDefinition = "TIMESTAMP  ")
  private LocalDateTime createdAt;

  @Column(nullable = false, columnDefinition = "TIMESTAMP")
  private LocalDateTime updatedAt;

  @Column(columnDefinition = "TIMESTAMP")
  private LocalDateTime paidAt;

  @PrePersist
  private void prePersist() {
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
  }

  @PreUpdate
  private void preUpdate() {
    this.updatedAt = LocalDateTime.now();
  }
}