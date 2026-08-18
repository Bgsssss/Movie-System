package Zedd.movie.models.payment.res;

import Zedd.movie.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class PaymentResponse {
  private Long id;
  private Long reservationId;
  private BigDecimal amount;
  private PaymentStatus paymentStatus;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
  private LocalDateTime paidAt;
}