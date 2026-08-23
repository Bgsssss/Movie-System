package Zedd.movie.models.payment;

import Zedd.movie.enums.PaymentStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long>{

  boolean existsByReservationIdAndPaymentStatus(Long reservationId, PaymentStatus paymentStatus);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select p from Payment p where p.id = :id")
  Optional<Payment> findByIdForUpdate(@Param("id") Long id);

  @Query("""
      SELECT COALESCE(SUM(p.amount), 0)
      FROM Payment p
      WHERE p.paymentStatus = 'SUCCESS' AND p.paidAt BETWEEN :start AND :end
  """)
  BigDecimal getTotalRevenue(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

  @Query("""
      SELECT COUNT(p)
      FROM Payment p
      WHERE p.paymentStatus = 'SUCCESS' AND p.paidAt BETWEEN :start AND :end
  """)
  long countSuccessfulPayments(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

  @Query(value = """
      SELECT DATE(paid_at) as day, SUM(amount) as revenue
      FROM payments
      WHERE payment_status = 'SUCCESS' AND paid_at BETWEEN :start AND :end
      GROUP BY DATE(paid_at)
      ORDER BY day
  """, nativeQuery = true)
  List<Object[]> getDailyRevenue(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}